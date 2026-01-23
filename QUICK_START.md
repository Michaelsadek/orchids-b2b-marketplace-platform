# 🚀 TradeHub B2B Marketplace - Quick Start Guide

## Prerequisites Check

✅ **MySQL Status:** Running (MySQL80)  
✅ **Code Status:** Production-ready (Build: SUCCESS)  
✅ **Database:** tradehub_db (auto-created if not exists)

---

## 🔧 Quick Start Steps

### 1. **Start Backend (Spring Boot)**

```powershell
cd backend
mvn spring-boot:run
```

**Expected Output:**
- Server starts on `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health Check: `http://localhost:8080/actuator/health`

### 2. **Start Frontend (React)**

```powershell
cd frontend
npm install  # First time only
npm start
```

**Expected Output:**
- Frontend starts on `http://localhost:3000`
- Automatically opens in browser

---

## 🗄️ Database Setup

### Option 1: Auto-Initialize (Recommended for Development)

The application will auto-create the database on first run:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tradehub_db?createDatabaseIfNotExist=true
spring.jpa.hibernate.ddl-auto=validate
```

### Option 2: Manual Setup

If you need to manually create the database:

```sql
CREATE DATABASE IF NOT EXISTS tradehub_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tradehub_db;
```

Then run Flyway migrations:

```powershell
cd backend
mvn flyway:migrate
```

---

## 🔐 Default Credentials

### Admin User
- **Email:** `admin@tradehub.com`
- **Password:** `Admin@123`

### Test Buyer
- **Email:** `buyer@test.com`
- **Password:** `Test@123`

### Test Seller
- **Email:** `seller@test.com`
- **Password:** `Test@123`

---

## 🌐 Access Points

| Service | URL | Description |
|---------|-----|-------------|
| **Frontend** | http://localhost:3000 | Main application UI |
| **Backend API** | http://localhost:8080 | REST API |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | API Documentation |
| **Health Check** | http://localhost:8080/actuator/health | Server health status |
| **Metrics** | http://localhost:8080/actuator/metrics | Application metrics |

---

## 🐛 Troubleshooting

### Backend Won't Start

**Error:** `Cannot resolve reference to bean 'userRepository'`

**Solution:**
1. Check MySQL is running: `Get-Service MySQL80`
2. Verify database exists: Connect to MySQL and check `tradehub_db`
3. Run migrations: `mvn flyway:migrate`
4. Check credentials in `application.properties`

**Error:** `Table doesn't exist`

**Solution:**
```powershell
cd backend
mvn flyway:clean  # WARNING: Deletes all data!
mvn flyway:migrate
```

### Frontend Won't Start

**Error:** `npm ERR! missing script: start`

**Solution:**
```powershell
cd frontend
npm install
npm start
```

### Database Connection Failed

**Check MySQL Status:**
```powershell
Get-Service MySQL80
# If stopped:
Start-Service MySQL80
```

**Test Connection:**
```powershell
mysql -u root -p
# Enter password when prompted
```

---

## 📊 Feature Flags (Controlled GA)

The platform includes feature flags for Controlled GA:

```bash
# Check feature flag status
curl http://localhost:8080/api/admin/feature-flags

# Toggle a feature
curl -X POST http://localhost:8080/api/admin/feature-flags/FEATURE_NAME/toggle
```

### Available Features:
- `ADVANCED_SEARCH` - Advanced search functionality
- `BULK_OPERATIONS` - Bulk import/export
- `ANALYTICS_DASHBOARD` - Analytics dashboard
- `AI_RECOMMENDATIONS` - AI-powered recommendations
- `MULTI_CURRENCY` - Multi-currency support

---

## 🚨 Emergency Kill Switch

In case of critical issues:

```bash
# Activate kill switch (disables all non-essential features)
curl -X POST http://localhost:8080/api/admin/kill-switch/activate

# Deactivate kill switch
curl -X POST http://localhost:8080/api/admin/kill-switch/deactivate
```

---

## 📝 Next Steps

1. ✅ Start backend server
2. ✅ Start frontend application
3. ✅ Login with admin credentials
4. ✅ Explore the platform
5. ✅ Review Swagger API documentation
6. ✅ Test feature flags
7. ✅ Review monitoring dashboard

---

## 🎯 Controlled GA Parameters

**Current Limits:**
- Maximum Companies: 100 (hard limit)
- Max Transaction Value: $10,000 (hard limit)
- Manual Review Threshold: $5,000
- Geographic Restriction: Non-EU only
- Platform Designation: "Beta"

---

## 📚 Documentation

- **API Documentation:** http://localhost:8080/swagger-ui.html
- **Build Status:** See `FINAL_BUILD_STATUS.md`
- **Risk Register:** See `CONTROLLED_GA_RISK_REGISTER.md`
- **Executive Sign-Off:** See `GA_EXECUTIVE_SIGNOFF.md`

---

## 🆘 Support

For issues or questions:
1. Check `FINAL_BUILD_STATUS.md` for build information
2. Review `INCIDENT_RESPONSE_PLAYBOOK.md` for incident procedures
3. Check application logs in `backend/logs/`
4. Review database migrations in `backend/src/main/resources/db/migration/`

---

**Platform Status:** ✅ Production-Ready  
**Build Status:** ✅ SUCCESS  
**Controlled GA:** ✅ Ready for Launch

**🚀 Happy Trading! 🚀**
