# Real-Time Fraud Detection System

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)]()
[![Coverage](https://img.shields.io/badge/coverage-85%25-green.svg)]()
[![Quality Gate](https://img.shields.io/badge/quality%20gate-passed-brightgreen.svg)]()
[![Security](https://img.shields.io/badge/security-A-brightgreen.svg)]()
[![Java](https://img.shields.io/badge/Java-11-orange.svg)]()
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green.svg)]()
[![License](https://img.shields.io/badge/license-MIT-blue.svg)]()

A cloud-native, real-time fraud detection system built with Java Spring Boot, designed for high availability and scalability on Kubernetes. This system provides real-time transaction analysis, rule-based fraud detection, and comprehensive monitoring capabilities.

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Load Balancer │    │     Ingress     │    │   API Gateway   │
│    (External)   │────│   Controller    │────│   (Optional)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                    ┌───────────┴───────────┐
                    │                       │
            ┌───────▼────────┐    ┌────────▼────────┐
            │ Fraud Detection│    │ Fraud Detection │
            │   Service 1    │    │   Service N     │
            └───────┬────────┘    └────────┬────────┘
                    │                      │
            ┌───────┴──────────────────────┴───────┐
            │                                      │
    ┌───────▼────────┐  ┌────────────┐  ┌────────▼────────┐
    │     MySQL      │  │  RocketMQ  │  │ Alibaba Cloud   │
    │   Database     │  │   Queue    │  │  Log Service    │
    └────────────────┘  └────────────┘  └─────────────────┘
                    │
            ┌───────▼────────┐
            │     Redis      │
            │ Cache (Optional)│
            └────────────────┘
```

## 🚀 Features

- **Real-time Fraud Detection**: Rule-based detection with configurable thresholds
- **High Availability**: Kubernetes deployment with auto-scaling
- **Cloud Native**: Designed for cloud platforms (AWS EKS, GCP GKE, Alibaba ACK)
- **Monitoring & Observability**: Prometheus metrics, health checks, distributed tracing
- **Security**: JWT authentication, RBAC, network policies
- **Message Queue Integration**: RocketMQ for asynchronous processing
- **Distributed Logging**: Alibaba Cloud Log Service integration
- **Optional Caching**: Redis for performance optimization (configurable)

## 📋 Prerequisites

- Java 11+
- Maven 3.6+
- Docker 20.10+
- Kubernetes 1.20+
- Helm 3.0+

## 🛠️ Quick Start

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd fraud-detection/backend
   ```

2. **Build the application**
   ```bash
   ./scripts/build.sh
   ```

3. **Run tests**
   ```bash
   ./scripts/test.sh all
   ```

4. **Start the application**
   ```bash
   mvn spring-boot:run
   ```

### Kubernetes Deployment

1. **Build and push Docker image**
   ```bash
   export REGISTRY=your-registry.com
   export PUSH_IMAGE=true
   ./scripts/build.sh v1.0.0
   ```

2. **Deploy using Helm**
   ```bash
   export ENVIRONMENT=dev
   ./scripts/deploy.sh
   ```

3. **Verify deployment**
   ```bash
   kubectl get pods -l app.kubernetes.io/name=fraud-detection
   kubectl get svc fraud-detection
   ```

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `FRAUD_AMOUNT_THRESHOLD` | Transaction amount threshold for fraud detection | `10000.0` |
| `FRAUD_SUSPICIOUS_ACCOUNTS` | Comma-separated list of suspicious accounts | `SUSP001,SUSP002,SUSP003` |
| `DB_HOST` | Database host | `mysql-service` |
| `DB_USERNAME` | Database username | `fraud_user` |
| `DB_PASSWORD` | Database password | `fraud_password` |
| `ROCKETMQ_ENABLED` | Enable RocketMQ integration | `true` |
| `ROCKETMQ_NAME_SERVER` | RocketMQ name server address | `rocketmq-nameserver:9876` |
| `REDIS_ENABLED` | Enable Redis caching | `false` |
| `REDIS_HOST` | Redis server host | `localhost` |
| `REDIS_PORT` | Redis server port | `6379` |
| `REDIS_PASSWORD` | Redis authentication password | `` |
| `REDIS_TIMEOUT` | Redis connection timeout | `2000ms` |
| `REDIS_POOL_MAX_ACTIVE` | Redis connection pool max active | `8` |
| `REDIS_POOL_MAX_IDLE` | Redis connection pool max idle | `8` |
| `JWT_SECRET` | JWT signing secret | `mySecretKeyForFraudDetection` |

### Redis Caching (Optional)

The system supports optional Redis caching for performance optimization:

**When Redis is Enabled** (`REDIS_ENABLED=true`):
- Account information is cached for faster lookups
- Risk reasons are cached to reduce database queries
- Significant performance improvement under high load
- Automatic cache invalidation on data updates

**When Redis is Disabled** (`REDIS_ENABLED=false`):
- System operates normally with direct database access
- Simpler deployment without additional infrastructure
- Suitable for development and low-traffic environments
- No performance impact on functionality

**Cache Configuration**:
- **TTL**: 1 hour (configurable)
- **Eviction**: Manual on data updates
- **Fallback**: Automatic fallback to database when cache is unavailable

### Fraud Detection Rules

The system implements the following fraud detection rules:

1. **Amount Threshold**: Transactions exceeding the configured threshold are flagged
2. **Suspicious Accounts**: Transactions involving predefined suspicious accounts
3. **Extensible**: Additional rules can be easily added to the `FraudDetectionService`

## 📊 API Documentation

### Authentication

```bash
# Login to get JWT token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}'
```

### Transaction Processing

```bash
# Process a transaction
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "ACC001",
    "recipientAccountId": "ACC002",
    "amount": 5000,
    "description": "Payment for services"
  }'
```

### Health Checks

```bash
# Application health
curl http://localhost:8080/actuator/health

# Readiness probe
curl http://localhost:8080/actuator/health/readiness

# Liveness probe
curl http://localhost:8080/actuator/health/liveness
```

### Metrics

```bash
# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Application metrics
curl http://localhost:8080/actuator/metrics
```

## 🧪 Testing

### Unit Tests
```bash
./scripts/test.sh unit
```

### Integration Tests
```bash
./scripts/test.sh integration
```

### API Tests
```bash
./scripts/test.sh api
```

### Load Tests
```bash
./scripts/test.sh load
```

### Resilience Tests
```bash
./scripts/test.sh resilience
```

### Test Coverage

Test coverage reports are generated using JaCoCo:
- **Location**: `target/site/jacoco/index.html`
- **Target Coverage**: >80%

## 📈 Monitoring

### Metrics

The application exposes the following custom metrics:

- `fraud.transactions.processed` - Total transactions processed
- `fraud.transactions.fraudulent` - Fraudulent transactions detected
- `fraud.transactions.normal` - Normal transactions processed
- `fraud.transactions.processing.time` - Transaction processing time
- `fraud.detection.time` - Fraud detection time

### Health Checks

- **Liveness**: `/actuator/health/liveness`
- **Readiness**: `/actuator/health/readiness`
- **Overall Health**: `/actuator/health`

### Logging

Structured logging with correlation IDs for distributed tracing:
```json
{
  "timestamp": "2024-01-01T12:00:00.000Z",
  "level": "INFO",
  "traceId": "abc123",
  "spanId": "def456",
  "logger": "com.hsbc.fraud.service.TransactionService",
  "message": "Transaction processed successfully",
  "transactionId": "TXN001"
}
```

## 🔒 Security

### Authentication & Authorization
- JWT-based authentication
- Role-based access control (RBAC)
- Secure endpoints with Spring Security

### Network Security
- Kubernetes Network Policies
- TLS encryption for external communication
- Service mesh integration ready

### Secrets Management
- Kubernetes Secrets for sensitive data
- Environment variable injection
- External secret management integration ready

## 🚀 Deployment Options

### Development Environment
```bash
helm install fraud-detection ./helm/fraud-detection \
  --values ./helm/fraud-detection/values-dev.yaml
```

### Production Environment
```bash
helm install fraud-detection ./helm/fraud-detection \
  --values ./helm/fraud-detection/values-prod.yaml \
  --set image.tag=v1.0.0 \
  --set replicaCount=5
```

### Cloud Platform Specific

#### AWS EKS
```bash
# Use AWS Load Balancer Controller
helm install fraud-detection ./helm/fraud-detection \
  --set ingress.className=alb \
  --set ingress.annotations."kubernetes\.io/ingress\.class"=alb
```

#### Google GKE
```bash
# Use Google Cloud Load Balancer
helm install fraud-detection ./helm/fraud-detection \
  --set ingress.className=gce
```

#### Alibaba ACK
```bash
# Use Alibaba Cloud Load Balancer
helm install fraud-detection ./helm/fraud-detection \
  --set ingress.className=nginx \
  --set ingress.annotations."service\.beta\.kubernetes\.io/alibaba-cloud-loadbalancer-spec"=slb.s1.small
```

## 🔧 Troubleshooting

### Common Issues

1. **Pod not starting**
   ```bash
   kubectl describe pod <pod-name>
   kubectl logs <pod-name>
   ```

2. **Database connection issues**
   ```bash
   kubectl exec -it <pod-name> -- nc -zv mysql-service 3306
   ```

3. **High memory usage**
   ```bash
   kubectl top pods
   # Adjust JVM settings in deployment
   ```

### Performance Tuning

1. **JVM Settings**
   ```yaml
   env:
   - name: JAVA_OPTS
     value: "-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
   ```

2. **Database Connection Pool**
   ```yaml
   spring:
     datasource:
       hikari:
         maximum-pool-size: 20
         minimum-idle: 5
   ```

## 📚 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Helm Documentation](https://helm.sh/docs/)
- [Prometheus Monitoring](https://prometheus.io/docs/)
- [RocketMQ Documentation](https://rocketmq.apache.org/docs/)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the troubleshooting guide above
- Refer to the comprehensive documentation in the `docs/` directory