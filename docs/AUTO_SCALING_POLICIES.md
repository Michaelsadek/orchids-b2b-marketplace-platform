# Auto-Scaling Policies & Configuration
## TradeHub B2B Marketplace

## 1. Architecture Overview

```
                    ┌─────────────────────────────────────────────────┐
                    │              Cloud Load Balancer                │
                    │         (AWS ALB / Azure App Gateway)           │
                    └─────────────────────┬───────────────────────────┘
                                          │
                    ┌─────────────────────┼───────────────────────────┐
                    │                     │                           │
              ┌─────▼─────┐       ┌───────▼───────┐           ┌───────▼───────┐
              │ Instance 1│       │  Instance 2   │    ...    │  Instance N   │
              │ (Spring)  │       │   (Spring)    │           │   (Spring)    │
              └─────┬─────┘       └───────┬───────┘           └───────┬───────┘
                    │                     │                           │
                    └─────────────────────┼───────────────────────────┘
                                          │
                    ┌─────────────────────┼───────────────────────────┐
                    │                     │                           │
              ┌─────▼─────┐       ┌───────▼───────┐           ┌───────▼───────┐
              │   Redis   │       │  MySQL Writer │           │ MySQL Readers │
              │  Cluster  │       │   (Primary)   │           │  (Replicas)   │
              └───────────┘       └───────────────┘           └───────────────┘
```

## 2. Auto-Scaling Policies

### 2.1 Application Tier Scaling

#### Scale-Out Policy (Add Instances)
| Trigger | Threshold | Cooldown | Action |
|---------|-----------|----------|--------|
| CPU Utilization | > 70% for 3 min | 300 sec | Add 2 instances |
| Memory Utilization | > 80% for 3 min | 300 sec | Add 1 instance |
| Request Latency (p95) | > 2s for 5 min | 300 sec | Add 2 instances |
| Active Connections | > 1000/instance | 180 sec | Add 1 instance |
| HTTP 429 Rate | > 5% of requests | 180 sec | Add 2 instances |

#### Scale-In Policy (Remove Instances)
| Trigger | Threshold | Cooldown | Action |
|---------|-----------|----------|--------|
| CPU Utilization | < 30% for 10 min | 600 sec | Remove 1 instance |
| Memory Utilization | < 40% for 10 min | 600 sec | Remove 1 instance |
| Request Latency (p95) | < 500ms for 15 min | 600 sec | Remove 1 instance |

#### Instance Limits
```yaml
autoscaling:
  minInstances: 2           # Always maintain HA
  maxInstances: 20          # Cost control ceiling
  desiredCapacity: 3        # Optimal baseline
  healthCheckGracePeriod: 180s
```

### 2.2 Scaling by Time (Scheduled)
| Schedule | Target Capacity | Reason |
|----------|-----------------|--------|
| Mon-Fri 08:00 UTC | 5 instances | Business hours start |
| Mon-Fri 18:00 UTC | 3 instances | Business hours end |
| Sat-Sun | 2 instances | Weekend baseline |
| Trade Show Events | 10 instances | Pre-scheduled surge |

## 3. AWS Auto Scaling Configuration

### 3.1 CloudFormation Template (Excerpt)
```yaml
# aws-autoscaling.yaml
AWSTemplateFormatVersion: '2010-09-09'
Description: TradeHub Auto-Scaling Configuration

Resources:
  TradeHubAutoScalingGroup:
    Type: AWS::AutoScaling::AutoScalingGroup
    Properties:
      AutoScalingGroupName: tradehub-asg
      LaunchTemplate:
        LaunchTemplateId: !Ref TradeHubLaunchTemplate
        Version: !GetAtt TradeHubLaunchTemplate.LatestVersionNumber
      MinSize: 2
      MaxSize: 20
      DesiredCapacity: 3
      HealthCheckType: ELB
      HealthCheckGracePeriod: 180
      TargetGroupARNs:
        - !Ref TradeHubTargetGroup
      VPCZoneIdentifier:
        - !Ref PrivateSubnet1
        - !Ref PrivateSubnet2
      Tags:
        - Key: Name
          Value: tradehub-instance
          PropagateAtLaunch: true

  # CPU-Based Scaling Policy
  CPUScaleOutPolicy:
    Type: AWS::AutoScaling::ScalingPolicy
    Properties:
      AutoScalingGroupName: !Ref TradeHubAutoScalingGroup
      PolicyType: TargetTrackingScaling
      TargetTrackingConfiguration:
        PredefinedMetricSpecification:
          PredefinedMetricType: ASGAverageCPUUtilization
        TargetValue: 70.0
        ScaleOutCooldown: 300
        ScaleInCooldown: 600

  # Request Count Scaling Policy
  RequestCountScaleOutPolicy:
    Type: AWS::AutoScaling::ScalingPolicy
    Properties:
      AutoScalingGroupName: !Ref TradeHubAutoScalingGroup
      PolicyType: TargetTrackingScaling
      TargetTrackingConfiguration:
        PredefinedMetricSpecification:
          PredefinedMetricType: ALBRequestCountPerTarget
          ResourceLabel: !Sub "${TradeHubLoadBalancer}/${TradeHubTargetGroup}"
        TargetValue: 1000.0
        ScaleOutCooldown: 180
        ScaleInCooldown: 600

  # Custom Latency-Based Alarm
  HighLatencyAlarm:
    Type: AWS::CloudWatch::Alarm
    Properties:
      AlarmName: tradehub-high-latency
      MetricName: TargetResponseTime
      Namespace: AWS/ApplicationELB
      Statistic: p95
      Period: 300
      EvaluationPeriods: 2
      Threshold: 2.0
      ComparisonOperator: GreaterThanThreshold
      AlarmActions:
        - !Ref ScaleOutOnLatencyPolicy
```

### 3.2 Kubernetes HPA Configuration (Alternative)
```yaml
# kubernetes-hpa.yaml
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: tradehub-hpa
  namespace: tradehub
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: tradehub-api
  minReplicas: 2
  maxReplicas: 20
  metrics:
    # CPU-based scaling
    - type: Resource
      resource:
        name: cpu
        target:
          type: Utilization
          averageUtilization: 70
    # Memory-based scaling
    - type: Resource
      resource:
        name: memory
        target:
          type: Utilization
          averageUtilization: 80
    # Custom metrics (requests per second)
    - type: Pods
      pods:
        metric:
          name: http_requests_per_second
        target:
          type: AverageValue
          averageValue: 500
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 60
      policies:
        - type: Percent
          value: 100
          periodSeconds: 60
        - type: Pods
          value: 4
          periodSeconds: 60
      selectPolicy: Max
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
        - type: Percent
          value: 25
          periodSeconds: 120
      selectPolicy: Min
```

## 4. Graceful Shutdown Configuration

### 4.1 Spring Boot Configuration
```yaml
# application.yaml
server:
  shutdown: graceful

spring:
  lifecycle:
    timeout-per-shutdown-phase: 30s

management:
  endpoint:
    health:
      probes:
        enabled: true
  health:
    livenessState:
      enabled: true
    readinessState:
      enabled: true
```

### 4.2 Load Balancer Deregistration
```
1. Instance receives SIGTERM
2. Mark instance as "draining" in LB
3. Stop accepting new connections
4. Complete in-flight requests (30s timeout)
5. Close database connections gracefully
6. Terminate instance
```

## 5. Failure Recovery Strategies

### 5.1 Instance Health Checks
| Check Type | Endpoint | Interval | Threshold |
|------------|----------|----------|-----------|
| Liveness | `/actuator/health/liveness` | 10s | 3 failures |
| Readiness | `/actuator/health/readiness` | 5s | 2 failures |
| Deep Health | `/actuator/health` | 30s | 2 failures |

### 5.2 Circuit Breaker Integration
- If circuit breaker opens, mark instance as unhealthy
- Auto-scaling replaces unhealthy instances
- Prevents cascading failures across the fleet

## 6. Monitoring & Alerts

### 6.1 Scaling Event Alerts
| Event | Severity | Notification |
|-------|----------|--------------|
| Scale-out triggered | Info | Slack/Email |
| Max instances reached | Warning | PagerDuty |
| Scale-in during peak hours | Warning | Slack |
| Instance launch failure | Critical | PagerDuty |
| Unhealthy instance terminated | Info | Slack |

### 6.2 Dashboard Metrics
- Current instance count vs. desired
- Scaling activity timeline
- Cost per hour (estimated)
- p95 latency trend
- Error rate correlation with scaling events

---
*Document Version: 1.0 | Last Updated: 2026-01-04*
