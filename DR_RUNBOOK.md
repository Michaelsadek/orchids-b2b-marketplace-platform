# DISASTER RECOVERY RUNBOOK
## Manual Execution Procedures

**Version:** 1.0  
**Effective Date:** January 19, 2026  
**Owner:** SRE Lead  
**Classification:** CONFIDENTIAL

**Recovery Objectives:**
- **RTO (Recovery Time Objective):** 4 hours
- **RPO (Recovery Point Objective):** 1 hour

---

## 1. DISASTER SCENARIOS

### 1.1 Covered Scenarios

- **Database Failure:** MySQL instance corruption or failure
- **Application Failure:** Complete application crash
- **Data Center Outage:** AWS region failure
- **Data Corruption:** Accidental data deletion or corruption
- **Security Breach:** Ransomware or data breach requiring rebuild

### 1.2 Out of Scope (Post-GA)

- Multi-region failover (not implemented)
- Automated disaster recovery
- Real-time replication

---

## 2. PRE-DISASTER PREPARATION

### 2.1 Backup Verification

**Daily Checks:**
```bash
# Verify latest database backup exists
aws s3 ls s3://tradehub-backups-prod/mysql/ --recursive | tail -1

# Expected: File from last 24 hours
# Format: mysql-backup-2026-01-19-02-00-00.sql.gz
```

**Weekly Restoration Test:**
```bash
# Restore to test environment
./scripts/restore-backup.sh \
  --backup-file mysql-backup-2026-01-19-02-00-00.sql.gz \
  --target-env test \
  --verify-only
```

### 2.2 Required Access

**Credentials Needed:**
- AWS Console access (root account)
- Database root password
- SSH keys for EC2 instances
- Stripe API keys
- AWS Secrets Manager access

**Contact List:**
- AWS Support: Premium Support (case creation)
- Database Administrator: dba@tradehub.com
- SRE Team: sre@tradehub.com
- CTO: cto@tradehub.com

---

## 3. DISASTER DETECTION

### 3.1 Indicators

**Database Failure:**
- Application cannot connect to database
- Health check endpoint returns DB error
- CloudWatch alarm: DatabaseConnections = 0

**Application Failure:**
- Health check endpoint unreachable
- 100% error rate on all requests
- CloudWatch alarm: TargetHealthCheckFailed

**Data Corruption:**
- Audit log hash chain verification fails
- User reports missing data
- Database integrity check fails

### 3.2 Initial Assessment (15 minutes)

**Step 1: Confirm Disaster**
```bash
# Check application health
curl https://api.tradehub.com/actuator/health

# Check database connectivity
mysql -h tradehub-db.cluster-xxxxx.rds.amazonaws.com -u admin -p -e "SELECT 1"

# Check CloudWatch alarms
aws cloudwatch describe-alarms --state-value ALARM
```

**Step 2: Declare Disaster**
```bash
# Notify stakeholders
./scripts/notify-disaster.sh \
  --severity CRITICAL \
  --type DATABASE_FAILURE \
  --message "Database instance unresponsive - initiating DR"

# Activate incident response
# See INCIDENT_RESPONSE_PLAYBOOK.md
```

**Step 3: Activate Kill Switch**
```bash
# Disable all platform features
curl -X POST https://api.tradehub.com/api/admin/feature-flags/kill-switch/activate \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d "reason=Disaster recovery in progress"
```

---

## 4. DATABASE DISASTER RECOVERY

### 4.1 Scenario: Database Instance Failure

**Timeline:** 2-4 hours

**Step 1: Identify Latest Backup (5 min)**
```bash
# List all backups
aws s3 ls s3://tradehub-backups-prod/mysql/ --recursive | sort

# Identify latest backup
LATEST_BACKUP=$(aws s3 ls s3://tradehub-backups-prod/mysql/ --recursive | sort | tail -1 | awk '{print $4}')

echo "Latest backup: $LATEST_BACKUP"
# Expected: mysql-backup-2026-01-19-02-00-00.sql.gz
```

**Step 2: Create New RDS Instance (30 min)**
```bash
# Create new RDS instance
aws rds create-db-instance \
  --db-instance-identifier tradehub-db-recovery \
  --db-instance-class db.t3.medium \
  --engine mysql \
  --engine-version 8.0.35 \
  --master-username admin \
  --master-user-password $DB_PASSWORD \
  --allocated-storage 100 \
  --vpc-security-group-ids sg-xxxxx \
  --db-subnet-group-name tradehub-db-subnet \
  --backup-retention-period 7 \
  --multi-az false \
  --publicly-accessible false

# Wait for instance to be available (20-30 minutes)
aws rds wait db-instance-available --db-instance-identifier tradehub-db-recovery
```

**Step 3: Download and Restore Backup (60 min)**
```bash
# Download backup from S3
aws s3 cp s3://tradehub-backups-prod/mysql/$LATEST_BACKUP /tmp/

# Decompress backup
gunzip /tmp/$LATEST_BACKUP

# Get new RDS endpoint
NEW_DB_ENDPOINT=$(aws rds describe-db-instances \
  --db-instance-identifier tradehub-db-recovery \
  --query 'DBInstances[0].Endpoint.Address' \
  --output text)

# Restore backup
mysql -h $NEW_DB_ENDPOINT -u admin -p tradehub_prod < /tmp/mysql-backup-*.sql

# Verify restoration
mysql -h $NEW_DB_ENDPOINT -u admin -p -e "
  USE tradehub_prod;
  SELECT COUNT(*) FROM users;
  SELECT COUNT(*) FROM companies;
  SELECT COUNT(*) FROM rfqs;
  SELECT COUNT(*) FROM audit_logs;
"
```

**Step 4: Update Application Configuration (15 min)**
```bash
# Update database endpoint in AWS Secrets Manager
aws secretsmanager update-secret \
  --secret-id tradehub/production/db-endpoint \
  --secret-string "{\"endpoint\":\"$NEW_DB_ENDPOINT\"}"

# Update environment variable
export SPRING_DATASOURCE_URL="jdbc:mysql://$NEW_DB_ENDPOINT:3306/tradehub_prod"

# Restart application
kubectl rollout restart deployment/tradehub-backend

# Wait for rollout
kubectl rollout status deployment/tradehub-backend
```

**Step 5: Verify Recovery (15 min)**
```bash
# Test database connectivity
curl https://api.tradehub.com/actuator/health

# Test critical user flows
curl -X POST https://api.tradehub.com/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123"}'

# Verify audit log integrity
curl -X POST https://api.tradehub.com/api/admin/audit/verify-chain \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

**Step 6: Deactivate Kill Switch (5 min)**
```bash
# Re-enable platform features
curl -X POST https://api.tradehub.com/api/admin/feature-flags/kill-switch/deactivate \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Notify users
./scripts/notify-users.sh --message "Platform restored - services operational"
```

**Total Time:** ~2 hours (excluding RDS provisioning wait time)

---

### 4.2 Scenario: Data Corruption

**Timeline:** 1-2 hours

**Step 1: Identify Corruption Scope (15 min)**
```bash
# Check audit log integrity
curl -X POST https://api.tradehub.com/api/admin/audit/verify-chain \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# If tampering detected, identify affected records
mysql -h $DB_ENDPOINT -u admin -p -e "
  SELECT * FROM audit_logs 
  WHERE sequence_number > [LAST_VALID_SEQUENCE]
  ORDER BY sequence_number;
"
```

**Step 2: Restore from Point-in-Time (45 min)**
```bash
# Identify last known good backup
GOOD_BACKUP="mysql-backup-2026-01-18-02-00-00.sql.gz"

# Download and restore
aws s3 cp s3://tradehub-backups-prod/mysql/$GOOD_BACKUP /tmp/
gunzip /tmp/$GOOD_BACKUP
mysql -h $DB_ENDPOINT -u admin -p tradehub_prod < /tmp/mysql-backup-*.sql
```

**Step 3: Replay Transactions (30 min)**
```bash
# Export transactions from audit logs after backup time
mysql -h $DB_ENDPOINT -u admin -p -e "
  SELECT * FROM audit_logs 
  WHERE timestamp > '[BACKUP_TIME]'
  AND action IN ('RFQ_CREATE', 'BID_SUBMIT', 'PAYMENT_PROCESS')
  ORDER BY timestamp;
" > /tmp/transactions-to-replay.csv

# Manual review and replay
# (This requires manual intervention to avoid re-applying corrupted data)
```

---

## 5. APPLICATION DISASTER RECOVERY

### 5.1 Scenario: Complete Application Failure

**Timeline:** 30-60 minutes

**Step 1: Redeploy Application (20 min)**
```bash
# Pull latest Docker image
docker pull tradehub/backend:latest

# Deploy to Kubernetes
kubectl apply -f k8s/deployment.yaml

# Scale to 3 replicas
kubectl scale deployment/tradehub-backend --replicas=3

# Wait for rollout
kubectl rollout status deployment/tradehub-backend
```

**Step 2: Verify Health (10 min)**
```bash
# Check pod status
kubectl get pods -l app=tradehub-backend

# Check logs
kubectl logs -l app=tradehub-backend --tail=100

# Test health endpoint
curl https://api.tradehub.com/actuator/health
```

**Step 3: Restore Services (10 min)**
```bash
# Deactivate kill switch
curl -X POST https://api.tradehub.com/api/admin/feature-flags/kill-switch/deactivate \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Monitor error rate
kubectl logs -f -l app=tradehub-backend | grep ERROR
```

---

## 6. DATA CENTER OUTAGE (AWS REGION FAILURE)

### 6.1 Scenario: AWS us-east-1 Region Failure

**Timeline:** 4-8 hours (manual multi-region setup)

**⚠️ WARNING:** Multi-region deployment NOT implemented in Controlled GA

**Manual Procedure:**

**Step 1: Provision Resources in Secondary Region (2 hours)**
```bash
# Switch to us-west-2
export AWS_DEFAULT_REGION=us-west-2

# Create RDS instance in new region
aws rds create-db-instance \
  --db-instance-identifier tradehub-db-west \
  --db-instance-class db.t3.medium \
  --engine mysql \
  --master-username admin \
  --master-user-password $DB_PASSWORD \
  --allocated-storage 100

# Create EKS cluster (if not exists)
eksctl create cluster --name tradehub-west --region us-west-2

# Deploy application
kubectl apply -f k8s/deployment.yaml
```

**Step 2: Restore Latest Backup (2 hours)**
```bash
# Download latest backup (cross-region)
aws s3 cp s3://tradehub-backups-prod/mysql/$LATEST_BACKUP /tmp/ --region us-east-1

# Upload to new region
aws s3 cp /tmp/$LATEST_BACKUP s3://tradehub-backups-west/ --region us-west-2

# Restore to new RDS instance
# (Follow database recovery steps above)
```

**Step 3: Update DNS (30 min)**
```bash
# Update Route 53 to point to new region
aws route53 change-resource-record-sets \
  --hosted-zone-id Z1234567890ABC \
  --change-batch file://dns-failover.json

# DNS propagation: 5-30 minutes
```

**Step 4: Verify and Monitor (30 min)**
```bash
# Test from multiple locations
curl https://api.tradehub.com/actuator/health

# Monitor traffic shift
aws cloudwatch get-metric-statistics \
  --namespace AWS/ELB \
  --metric-name RequestCount \
  --dimensions Name=LoadBalancer,Value=tradehub-west \
  --start-time 2026-01-19T12:00:00Z \
  --end-time 2026-01-19T14:00:00Z \
  --period 300 \
  --statistics Sum
```

---

## 7. SECURITY BREACH RECOVERY

### 7.1 Scenario: Ransomware or Data Breach

**Timeline:** 4-8 hours

**Step 1: Isolate Compromised Systems (15 min)**
```bash
# Activate kill switch
curl -X POST https://api.tradehub.com/api/admin/feature-flags/kill-switch/activate \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d "reason=Security breach - system isolation"

# Terminate all sessions
curl -X POST https://api.tradehub.com/api/admin/security/revoke-all-sessions \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Disable all API keys
curl -X POST https://api.tradehub.com/api/admin/security/disable-all-api-keys \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

**Step 2: Forensic Analysis (2 hours)**
```bash
# Capture system state
kubectl get all -o yaml > /tmp/k8s-state.yaml
kubectl logs -l app=tradehub-backend --since=24h > /tmp/app-logs.txt

# Export audit logs
mysql -h $DB_ENDPOINT -u admin -p -e "
  SELECT * FROM audit_logs 
  WHERE timestamp > DATE_SUB(NOW(), INTERVAL 7 DAY)
" > /tmp/audit-logs-forensics.csv

# Preserve evidence
aws s3 cp /tmp/audit-logs-forensics.csv s3://tradehub-forensics/$(date +%Y%m%d)/
```

**Step 3: Clean Rebuild (3 hours)**
```bash
# Delete compromised resources
kubectl delete deployment tradehub-backend
kubectl delete pods --all

# Pull fresh images
docker pull tradehub/backend:latest

# Redeploy from known-good state
kubectl apply -f k8s/deployment-clean.yaml

# Restore database from pre-breach backup
# (Follow database recovery steps)
```

**Step 4: Security Hardening (1 hour)**
```bash
# Rotate all secrets
./scripts/rotate-all-secrets.sh

# Force password reset for all users
mysql -h $DB_ENDPOINT -u admin -p -e "
  UPDATE users SET password_reset_required = TRUE;
"

# Enable enhanced monitoring
./scripts/enable-enhanced-monitoring.sh
```

**Step 5: Breach Notification (24-72 hours)**
```bash
# GDPR requires notification within 72 hours
# See INCIDENT_RESPONSE_PLAYBOOK.md Section 5.2

# Notify affected users
./scripts/notify-breach.sh --template gdpr-breach-notification

# File breach report with DPA
# Contact: dpo@tradehub.com
```

---

## 8. ROLLBACK PROCEDURES

### 8.1 Application Rollback

**Scenario:** Bad deployment causing errors

**Timeline:** 10-15 minutes

```bash
# Rollback to previous version
kubectl rollout undo deployment/tradehub-backend

# Verify rollback
kubectl rollout status deployment/tradehub-backend

# Check application version
curl https://api.tradehub.com/actuator/info | jq '.build.version'
```

### 8.2 Database Rollback

**Scenario:** Failed migration

**Timeline:** 30-60 minutes

```bash
# Restore from pre-migration backup
BACKUP_FILE="mysql-backup-pre-migration-2026-01-19.sql.gz"

aws s3 cp s3://tradehub-backups-prod/mysql/$BACKUP_FILE /tmp/
gunzip /tmp/$BACKUP_FILE
mysql -h $DB_ENDPOINT -u admin -p tradehub_prod < /tmp/mysql-backup-*.sql

# Verify schema version
mysql -h $DB_ENDPOINT -u admin -p -e "
  SELECT version FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 1;
"
```

---

## 9. POST-RECOVERY VERIFICATION

### 9.1 Verification Checklist

**Application Health:**
- [ ] Health check endpoint returns 200 OK
- [ ] All pods running (kubectl get pods)
- [ ] No errors in logs (last 15 minutes)
- [ ] Database connectivity verified

**Business Functions:**
- [ ] User login working
- [ ] RFQ creation working
- [ ] Bid submission working
- [ ] Payment processing working
- [ ] Document upload working

**Data Integrity:**
- [ ] Audit log hash chain valid
- [ ] User count matches expected
- [ ] Transaction count matches expected
- [ ] No missing data reported

**Security:**
- [ ] All secrets rotated (if breach)
- [ ] No unauthorized access detected
- [ ] Audit logs complete
- [ ] Kill switch deactivated

### 9.2 Verification Commands

```bash
# Full system health check
./scripts/verify-recovery.sh

# Expected output:
# ✓ Application health: OK
# ✓ Database connectivity: OK
# ✓ Redis connectivity: OK
# ✓ Audit log integrity: VALID
# ✓ User authentication: OK
# ✓ Payment processing: OK
# ✓ All critical features: OPERATIONAL
```

---

## 10. POST-DISASTER ACTIONS

### 10.1 Immediate (0-24 hours)

- [ ] Notify all stakeholders of recovery
- [ ] Document incident timeline
- [ ] Preserve forensic evidence
- [ ] Update status page
- [ ] Monitor for recurring issues

### 10.2 Short-Term (1-7 days)

- [ ] Conduct post-mortem meeting
- [ ] Update runbooks based on lessons learned
- [ ] Implement preventive measures
- [ ] Test recovery procedures
- [ ] File insurance claim (if applicable)

### 10.3 Long-Term (1-3 months)

- [ ] Implement automated failover
- [ ] Multi-region deployment
- [ ] Enhanced monitoring
- [ ] Disaster recovery drills
- [ ] Update RTO/RPO targets

---

## 11. CONTACT INFORMATION

**Emergency Contacts:**
- **SRE Lead:** sre-lead@tradehub.com / +1-XXX-XXX-XXXX
- **CTO:** cto@tradehub.com / +1-XXX-XXX-XXXX
- **CISO:** ciso@tradehub.com / +1-XXX-XXX-XXXX
- **AWS Support:** Premium Support (case creation)

**External Vendors:**
- **Stripe Support:** https://support.stripe.com
- **Database Consultant:** dba-consultant@example.com

---

## 12. APPENDIX: BACKUP SCHEDULE

**Automated Backups:**
- **Frequency:** Hourly (incremental), Daily (full)
- **Retention:** 30 days
- **Location:** S3 bucket `tradehub-backups-prod`
- **Encryption:** AES-256

**Manual Backups:**
- Before major deployments
- Before database migrations
- Before configuration changes

**Backup Verification:**
- Daily automated verification
- Weekly restoration test to staging environment

---

**Last Updated:** January 19, 2026  
**Next Drill:** February 19, 2026  
**Owner:** SRE Lead

---

**END OF DISASTER RECOVERY RUNBOOK**
