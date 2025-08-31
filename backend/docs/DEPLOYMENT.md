# Real-Time Fraud Detection System Deployment Guide

This guide provides detailed instructions for deploying the Real-Time Fraud Detection System across different environments and cloud platforms.

## Deployment Architecture Overview

```mermaid
graph TB
    subgraph "Local Development Environment"
        LOCAL_APP[Local Application]
        LOCAL_DB[(Local MySQL)]
        LOCAL_REDIS[(Local Redis - Optional)]
    end
    
    subgraph "Kubernetes Production Environment"
        K8S_CLUSTER[Kubernetes Cluster]
        MYSQL_CLUSTER[(MySQL Master-Slave Cluster)]
        REDIS_CLUSTER[(Redis Cluster - Optional)]
        ROCKETMQ_CLUSTER[RocketMQ Cluster]
        MONITORING[Monitoring Stack]
    end
    
    subgraph "Cloud Services"
        ALIBABA_CLOUD[Alibaba Cloud Services]
        AWS_SERVICES[AWS Services]
        GCP_SERVICES[GCP Services]
    end
    
    LOCAL_APP --> LOCAL_DB
    LOCAL_APP -.-> LOCAL_REDIS
    
    K8S_CLUSTER --> MYSQL_CLUSTER
    K8S_CLUSTER -.-> REDIS_CLUSTER
    K8S_CLUSTER --> ROCKETMQ_CLUSTER
    K8S_CLUSTER --> MONITORING
    
    K8S_CLUSTER -.-> ALIBABA_CLOUD
    K8S_CLUSTER -.-> AWS_SERVICES
    K8S_CLUSTER -.-> GCP_SERVICES
```

## Table of Contents

- [Prerequisites](#prerequisites)
- [Environment Setup](#environment-setup)
- [Local Development](#local-development)
- [Kubernetes Deployment](#kubernetes-deployment)
- [Cloud Platform Specific](#cloud-platform-specific)
- [Monitoring Setup](#monitoring-setup)
- [Troubleshooting](#troubleshooting)

## Prerequisites

### Required Tools

| Tool | Version | Purpose |
|------|---------|---------| 
| Java | 11+ | Runtime environment |
| Maven | 3.6+ | Build tool |
| Docker | 20.10+ | Containerization |
| kubectl | 1.20+ | Kubernetes CLI |
| Helm | 3.0+ | Package manager |
| Git | 2.0+ | Version control |

### Installation Commands

#### Ubuntu/Debian
```bash
# Java 11
sudo apt update
sudo apt install openjdk-11-jdk

# Maven
sudo apt install maven

# Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# kubectl
curl -LO "https://dl.k8s.io/release/$(curl -L -s https://dl.k8s.io/release/stable.txt)/bin/linux/amd64/kubectl"
sudo install -o root -g root -m 0755 kubectl /usr/local/bin/kubectl

# Helm
curl https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 | bash
```

#### macOS
```bash
# Using Homebrew
brew install openjdk@11 maven docker kubectl helm
```

#### Windows
```powershell
# Using Chocolatey
choco install openjdk11 maven docker-desktop kubernetes-cli kubernetes-helm
```

## Environment Setup

### Environment Variables

Create environment-specific configuration files:

#### Development (.env.dev)
```bash
# Application
SPRING_PROFILES_ACTIVE=dev
LOG_LEVEL=DEBUG

# Database
DB_HOST=localhost
DB_PORT=3306
DB_NAME=fraud_detection_dev
DB_USERNAME=dev_user
DB_PASSWORD=dev_password

# Fraud Detection
FRAUD_AMOUNT_THRESHOLD=5000.0
FRAUD_SUSPICIOUS_ACCOUNTS=SUSP001,SUSP002

# Redis Cache (Optional)
REDIS_ENABLED=false

# Message Queue
ROCKETMQ_ENABLED=false

# Security
JWT_SECRET=dev_secret_key
JWT_EXPIRATION=86400000
```

#### Staging (.env.staging)
```bash
# Application
SPRING_PROFILES_ACTIVE=staging
LOG_LEVEL=INFO

# Database
DB_HOST=staging-mysql.internal
DB_PORT=3306
DB_NAME=fraud_detection_staging
DB_USERNAME=staging_user
DB_PASSWORD=staging_secure_password

# Fraud Detection
FRAUD_AMOUNT_THRESHOLD=10000.0
FRAUD_SUSPICIOUS_ACCOUNTS=SUSP001,SUSP002,SUSP003

# Redis Cache (Optional)
REDIS_ENABLED=true
REDIS_HOST=staging-redis
REDIS_PORT=6379
REDIS_PASSWORD=staging_redis_password

# Message Queue
ROCKETMQ_ENABLED=true
ROCKETMQ_NAME_SERVER=staging-rocketmq:9876

# Security
JWT_SECRET=staging_secret_key
JWT_EXPIRATION=86400000
```

#### Production (.env.prod)
```bash
# Application
SPRING_PROFILES_ACTIVE=prod
LOG_LEVEL=WARN

# Database
DB_HOST=prod-mysql-cluster.internal
DB_PORT=3306
DB_NAME=fraud_detection
DB_USERNAME=prod_user
DB_PASSWORD=${DB_PASSWORD_FROM_SECRET}

# Fraud Detection
FRAUD_AMOUNT_THRESHOLD=10000.0
FRAUD_SUSPICIOUS_ACCOUNTS=${SUSPICIOUS_ACCOUNTS_FROM_CONFIG}

# Redis Cache (Optional)
REDIS_ENABLED=true
REDIS_HOST=prod-redis-cluster
REDIS_PORT=6379
REDIS_PASSWORD=${REDIS_PASSWORD_FROM_SECRET}

# Message Queue
ROCKETMQ_ENABLED=true
ROCKETMQ_NAME_SERVER=prod-rocketmq-cluster:9876

# Security
JWT_SECRET=${JWT_SECRET_FROM_SECRET}
JWT_EXPIRATION=86400000

# Monitoring
MONITORING_ENABLED=true
METRICS_EXPORT_ENABLED=true
```

## Local Development

### 1. Database Setup

#### Using Docker Compose
```yaml
# docker-compose.dev.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: fraud_detection_dev
      MYSQL_USER: dev_user
      MYSQL_PASSWORD: dev_password
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./scripts/init.sql:/docker-entrypoint-initdb.d/init.sql

  redis:
    image: redis:6.2-alpine
    ports:
      - "6379:6379"
    # Optional: Comment out if Redis is not needed
    profiles:
      - redis

volumes:
  mysql_data:
```

#### Start Services
```bash
docker-compose -f docker-compose.dev.yml up -d
```

### 2. Application Startup

#### Method 1: Maven
```bash
# Load environment variables
source .env.dev

# Run application
mvn spring-boot:run
```

#### Method 2: IDE
1. Import project into your IDE
2. Set environment variables in run configuration
3. Run `FraudDetectionApplication.main()`

#### Method 3: Docker
```bash
# Build image
./scripts/build.sh dev

# Run container
docker run -d \
  --name fraud-detection-dev \
  --env-file .env.dev \
  -p 8080:8080 \
  fraud-detection:dev
```

### 3. Verification

```bash
# Health check
curl http://localhost:8080/actuator/health

# API documentation
open http://localhost:8080/swagger-ui.html

# Test transaction
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -d '{
    "accountId": "ACC001",
    "recipientAccountId": "ACC002",
    "amount": 1000,
    "description": "Test transaction"
  }'
```

## Kubernetes Deployment

### 1. Cluster Preparation

#### Create Namespace
```bash
kubectl create namespace fraud-detection
kubectl label namespace fraud-detection istio-injection=enabled  # If using Istio
```

#### Setup RBAC
```bash
kubectl apply -f k8s/base/rbac.yaml -n fraud-detection
```

### 2. Database Setup

#### MySQL Deployment
```bash
# Using Helm
helm repo add bitnami https://charts.bitnami.com/bitnami
helm repo update

helm install mysql bitnami/mysql \
  --namespace fraud-detection \
  --set auth.rootPassword=rootpassword \
  --set auth.database=fraud_detection \
  --set auth.username=fraud_user \
  --set auth.password=fraud_password \
  --set primary.persistence.enabled=true \
  --set primary.persistence.size=20Gi
```

#### Redis Deployment (Optional)

**Note**: Redis is optional and only needed for performance optimization in high-traffic environments.

```bash
# Only install if Redis caching is required
helm install redis bitnami/redis \
  --namespace fraud-detection \
  --set auth.enabled=true \
  --set auth.password=redispassword \
  --set master.persistence.enabled=true \
  --set master.persistence.size=8Gi

# Set Redis configuration in application
# REDIS_ENABLED=true
# REDIS_HOST=redis-master
# REDIS_PASSWORD=redispassword
```

### 3. Application Deployment

#### Method 1: Using Helm (Recommended)
```bash
# Development
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --values ./helm/fraud-detection/values-dev.yaml

# Staging
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --values ./helm/fraud-detection/values-staging.yaml \
  --set image.tag=v1.0.0

# Production
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --values ./helm/fraud-detection/values-prod.yaml \
  --set image.tag=v1.0.0 \
  --set replicaCount=5
```

#### Method 2: Using Kustomize
```bash
# Development
kubectl apply -k k8s/overlays/dev

# Staging
kubectl apply -k k8s/overlays/staging

# Production
kubectl apply -k k8s/overlays/prod
```

#### Method 3: Direct YAML
```bash
kubectl apply -f k8s/base/ -n fraud-detection
```

### 4. Verification

```bash
# Check deployment status
kubectl get pods -n fraud-detection
kubectl get svc -n fraud-detection
kubectl get ingress -n fraud-detection

# Check logs
kubectl logs -f deployment/fraud-detection -n fraud-detection

# Port forward for testing
kubectl port-forward svc/fraud-detection 8080:80 -n fraud-detection
```

## Cloud Platform Specific

### AWS EKS

#### 1. Cluster Setup
```bash
# Install eksctl
curl --silent --location "https://github.com/weaveworks/eksctl/releases/latest/download/eksctl_$(uname -s)_amd64.tar.gz" | tar xz -C /tmp
sudo mv /tmp/eksctl /usr/local/bin

# Create cluster
eksctl create cluster \
  --name fraud-detection-cluster \
  --version 1.24 \
  --region us-west-2 \
  --nodegroup-name standard-workers \
  --node-type m5.large \
  --nodes 3 \
  --nodes-min 1 \
  --nodes-max 4 \
  --managed
```

#### 2. AWS Load Balancer Controller
```bash
# Install AWS Load Balancer Controller
helm repo add eks https://aws.github.io/eks-charts
helm repo update

helm install aws-load-balancer-controller eks/aws-load-balancer-controller \
  -n kube-system \
  --set clusterName=fraud-detection-cluster \
  --set serviceAccount.create=false \
  --set serviceAccount.name=aws-load-balancer-controller
```

#### 3. Application Deployment
```bash
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --set ingress.className=alb \
  --set ingress.annotations."kubernetes\.io/ingress\.class"=alb \
  --set ingress.annotations."alb\.ingress\.kubernetes\.io/scheme"=internet-facing \
  --set ingress.annotations."alb\.ingress\.kubernetes\.io/target-type"=ip
```

### Google GKE

#### 1. Cluster Setup
```bash
# Install gcloud CLI
curl https://sdk.cloud.google.com | bash
exec -l $SHELL

# Create cluster
gcloud container clusters create fraud-detection-cluster \
  --zone us-central1-a \
  --num-nodes 3 \
  --enable-autoscaling \
  --min-nodes 1 \
  --max-nodes 10 \
  --machine-type n1-standard-2
```

#### 2. Application Deployment
```bash
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --set ingress.className=gce \
  --set ingress.annotations."kubernetes\.io/ingress\.global-static-ip-name"=fraud-detection-ip
```

### Alibaba Cloud ACK

#### 1. Cluster Setup
```bash
# Install aliyun CLI
wget https://aliyuncli.alicdn.com/aliyun-cli-linux-latest-amd64.tgz
tar xzvf aliyun-cli-linux-latest-amd64.tgz
sudo mv aliyun /usr/local/bin/

# Configure credentials
aliyun configure

# Create cluster (via console or CLI)
```

#### 2. Application Deployment
```bash
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --set ingress.className=nginx \
  --set ingress.annotations."service\.beta\.kubernetes\.io/alibaba-cloud-loadbalancer-spec"=slb.s1.small
```

## Monitoring Setup

### 1. Prometheus Stack

```bash
# Add Prometheus community Helm repository
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo update

# Install kube-prometheus-stack
helm install monitoring prometheus-community/kube-prometheus-stack \
  --namespace monitoring \
  --create-namespace \
  --set prometheus.prometheusSpec.serviceMonitorSelectorNilUsesHelmValues=false \
  --set grafana.adminPassword=admin123
```

### 2. Application Monitoring

```bash
# Create ServiceMonitor for application
kubectl apply -f - <<EOF
apiVersion: monitoring.coreos.com/v1
kind: ServiceMonitor
metadata:
  name: fraud-detection-metrics
  namespace: monitoring
spec:
  selector:
    matchLabels:
      app.kubernetes.io/name: fraud-detection
  endpoints:
  - port: http
    path: /actuator/prometheus
    interval: 30s
EOF
```

### 3. Grafana Dashboard

Import the provided Grafana dashboard:
- Dashboard ID: `fraud-detection-dashboard.json`
- Access: `http://<grafana-url>/dashboards`

### 4. Alerting Rules

```yaml
# fraud-detection-alerts.yaml
apiVersion: monitoring.coreos.com/v1
kind: PrometheusRule
metadata:
  name: fraud-detection-alerts
  namespace: monitoring
spec:
  groups:
  - name: fraud-detection
    rules:
    - alert: HighFraudRate
      expr: rate(fraud_transactions_fraudulent_total[5m]) > 0.1
      for: 2m
      labels:
        severity: warning
      annotations:
        summary: "High fraud detection rate"
        description: "Fraud detection rate is {{ $value }} per second"
    
    - alert: ApplicationDown
      expr: up{job="fraud-detection"} == 0
      for: 1m
      labels:
        severity: critical
      annotations:
        summary: "Fraud Detection application is down"
        description: "The fraud detection application has been down for more than 1 minute"
```

## Troubleshooting

### Common Issues

#### 1. Pod Startup Issues

**Problem**: Pod stuck in `Pending` state
```bash
# Check events
kubectl describe pod <pod-name> -n fraud-detection

# Common causes and solutions:
# - Insufficient resources: Scale cluster or reduce resource requests
# - Image pull errors: Check image name and registry access
# - Volume mount issues: Verify PVC and storage class
```

**Problem**: Pod in `CrashLoopBackOff`
```bash
# Check logs
kubectl logs <pod-name> -n fraud-detection --previous

# Common causes:
# - Database connection issues
# - Missing environment variables
# - Application configuration errors
```

#### 2. Database Connection Issues

**Problem**: Cannot connect to database
```bash
# Test database connectivity
kubectl run mysql-client --image=mysql:8.0 -it --rm --restart=Never -- \
  mysql -h mysql-service -u fraud_user -p

# Check database service
kubectl get svc mysql-service -n fraud-detection
kubectl describe svc mysql-service -n fraud-detection
```

#### 3. Ingress Issues

**Problem**: Cannot access application externally
```bash
# Check ingress status
kubectl get ingress -n fraud-detection
kubectl describe ingress fraud-detection-ingress -n fraud-detection

# Check ingress controller
kubectl get pods -n ingress-nginx
kubectl logs -f deployment/ingress-nginx-controller -n ingress-nginx
```

#### 4. Performance Issues

**Problem**: High response times
```bash
# Check resource usage
kubectl top pods -n fraud-detection
kubectl top nodes

# Check HPA status
kubectl get hpa -n fraud-detection
kubectl describe hpa fraud-detection-hpa -n fraud-detection

# Scale manually if needed
kubectl scale deployment fraud-detection --replicas=5 -n fraud-detection
```

### Debugging Commands

```bash
# Get all resources
kubectl get all -n fraud-detection

# Check events
kubectl get events -n fraud-detection --sort-by='.lastTimestamp'

# Execute commands in pod
kubectl exec -it <pod-name> -n fraud-detection -- /bin/bash

# Port forward for debugging
kubectl port-forward <pod-name> 8080:8080 -n fraud-detection

# Check resource usage
kubectl top pods -n fraud-detection
kubectl top nodes

# View logs
kubectl logs -f deployment/fraud-detection -n fraud-detection
kubectl logs <pod-name> -n fraud-detection --previous
```

### Health Checks

```bash
# Application health
curl http://<app-url>/actuator/health

# Detailed health information
curl http://<app-url>/actuator/health/liveness
curl http://<app-url>/actuator/health/readiness

# Metrics endpoint
curl http://<app-url>/actuator/metrics
curl http://<app-url>/actuator/prometheus
```

### Log Analysis

```bash
# Search for errors in logs
kubectl logs deployment/fraud-detection -n fraud-detection | grep ERROR

# Follow logs with timestamp
kubectl logs -f deployment/fraud-detection -n fraud-detection --timestamps

# Get logs from all pods
kubectl logs -l app.kubernetes.io/name=fraud-detection -n fraud-detection
```

## Rollback Procedures

### Helm Rollback
```bash
# List releases
helm list -n fraud-detection

# Check release history
helm history fraud-detection -n fraud-detection

# Rollback to previous version
helm rollback fraud-detection -n fraud-detection

# Rollback to specific revision
helm rollback fraud-detection 2 -n fraud-detection
```

### Kubernetes Rollback
```bash
# Check rollout history
kubectl rollout history deployment/fraud-detection -n fraud-detection

# Rollback to previous version
kubectl rollout undo deployment/fraud-detection -n fraud-detection

# Rollback to specific revision
kubectl rollout undo deployment/fraud-detection --to-revision=2 -n fraud-detection
```

## Security Considerations

### 1. Network Security
- Enable network policies
- Use TLS for all communications
- Implement proper ingress rules

### 2. Secret Management
- Use Kubernetes secrets for sensitive data
- Consider external secret management (Vault, AWS Secrets Manager)
- Rotate secrets regularly

### 3. RBAC
- Implement least privilege access
- Use service accounts for applications
- Regular RBAC audits

### 4. Image Security
- Scan images for vulnerabilities
- Use minimal base images
- Keep images updated

## Performance Optimization

### 1. Resource Tuning
```yaml
resources:
  requests:
    memory: "512Mi"
    cpu: "250m"
  limits:
    memory: "1Gi"
    cpu: "500m"
```

### 2. JVM Tuning
```yaml
env:
- name: JAVA_OPTS
  value: "-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
```

### 3. Database Optimization
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

### 4. Caching Configuration
```yaml
spring:
  cache:
    type: redis
  redis:
    host: redis-service
    port: 6379
    timeout: 2000ms
```

This deployment guide provides comprehensive instructions for deploying the fraud detection system across different environments and platforms. Follow the appropriate sections based on your target environment and requirements.