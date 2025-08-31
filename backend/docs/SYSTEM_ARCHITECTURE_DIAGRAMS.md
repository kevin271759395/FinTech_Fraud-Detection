# System Architecture Diagrams

This document contains detailed architecture diagrams and design explanations for the Real-Time Fraud Detection System.

## 1. Overall System Architecture Diagram

### 1.1 High-Level Architecture View

```mermaid
graph TB
    subgraph "User Layer"
        WEB[Web Frontend Application]
        MOBILE[Mobile Application]
        API_CLIENT[Third-party API Client]
    end
    
    subgraph "Access Layer"
        CDN[CDN/WAF]
        LB[Load Balancer]
        GATEWAY[API Gateway]
    end
    
    subgraph "Kubernetes Cluster"
        subgraph "Application Services"
            FRAUD_SVC[Fraud Detection Service]
            TRANS_SVC[Transaction Processing Service]
            AUTH_SVC[Authentication & Authorization Service]
            NOTIFY_SVC[Notification Service]
        end
        
        subgraph "Data Services"
            MYSQL[(MySQL Master-Slave Cluster)]
            REDIS[(Redis Cluster - Optional)]
            ROCKETMQ[RocketMQ Cluster]
        end
        
        subgraph "Infrastructure"
            INGRESS[Ingress Controller]
            HPA[Horizontal Pod Autoscaler]
            MONITORING[Monitoring Components]
            LOGGING[Logging Components]
        end
    end
    
    subgraph "External Services"
        BANK_API[Banking Core System API]
        COMPLIANCE[Compliance System]
        AUDIT[Audit System]
        CLOUD_LOG[Alibaba Cloud Log Service]
    end
    
    WEB --> CDN
    MOBILE --> CDN
    API_CLIENT --> CDN
    
    CDN --> LB
    LB --> GATEWAY
    GATEWAY --> INGRESS
    
    INGRESS --> FRAUD_SVC
    INGRESS --> TRANS_SVC
    INGRESS --> AUTH_SVC
    
    FRAUD_SVC --> MYSQL
    FRAUD_SVC -.-> REDIS
    FRAUD_SVC --> ROCKETMQ
    
    TRANS_SVC --> MYSQL
    TRANS_SVC -.-> REDIS
    
    AUTH_SVC --> MYSQL
    AUTH_SVC -.-> REDIS
    
    NOTIFY_SVC --> ROCKETMQ
    NOTIFY_SVC --> CLOUD_LOG
    
    FRAUD_SVC --> BANK_API
    FRAUD_SVC --> COMPLIANCE
    FRAUD_SVC --> AUDIT
    
    HPA -.-> FRAUD_SVC
    HPA -.-> TRANS_SVC
    
    MONITORING -.-> FRAUD_SVC
    MONITORING -.-> TRANS_SVC
    
    LOGGING -.-> CLOUD_LOG
```

## 2. Fraud Detection Core Process Flow

### 2.1 Real-time Detection Flow

```mermaid
flowchart TD
    START([Receive Transaction Request]) --> AUTH{Authentication}
    AUTH -->|Failed| REJECT_AUTH[Reject: Authentication Failed]
    AUTH -->|Success| VALIDATE{Transaction Data Validation}
    
    VALIDATE -->|Invalid| REJECT_INVALID[Reject: Invalid Data]
    VALIDATE -->|Valid| CACHE_CHECK{Query Cache}
    
    CACHE_CHECK -->|Hit| RULE_ENGINE[Rule Engine Detection]
    CACHE_CHECK -->|Miss| DB_QUERY[Query Database]
    
    DB_QUERY --> REDIS_CHECK{Redis Enabled?}
    REDIS_CHECK -->|Yes| UPDATE_CACHE[Update Cache]
    REDIS_CHECK -->|No| RULE_ENGINE
    UPDATE_CACHE --> RULE_ENGINE
    
    RULE_ENGINE --> AMOUNT_CHECK{Amount Check}
    AMOUNT_CHECK -->|Exceeds Threshold| FRAUD_DETECTED[Mark as Fraudulent]
    AMOUNT_CHECK -->|Normal| ACCOUNT_CHECK{Account Check}
    
    ACCOUNT_CHECK -->|Suspicious Account| FRAUD_DETECTED
    ACCOUNT_CHECK -->|Normal Account| FREQUENCY_CHECK{Frequency Check}
    
    FREQUENCY_CHECK -->|High Frequency Anomaly| FRAUD_DETECTED
    FREQUENCY_CHECK -->|Normal Frequency| PATTERN_CHECK{Pattern Check}
    
    PATTERN_CHECK -->|Abnormal Pattern| FRAUD_DETECTED
    PATTERN_CHECK -->|Normal Pattern| APPROVED[Transaction Approved]
    
    FRAUD_DETECTED --> SAVE_FRAUD[Save Fraud Record]
    FRAUD_DETECTED --> SEND_ALERT[Send Alert]
    FRAUD_DETECTED --> LOG_EVENT[Log Event]
    FRAUD_DETECTED --> BLOCK_TRANS[Block Transaction]
    
    APPROVED --> SAVE_NORMAL[Save Normal Transaction]
    APPROVED --> UPDATE_METRICS[Update Metrics]
    
    SAVE_FRAUD --> END([Processing Complete])
    SAVE_NORMAL --> END
    REJECT_AUTH --> END
    REJECT_INVALID --> END
    SEND_ALERT --> END
    LOG_EVENT --> END
    BLOCK_TRANS --> END
    UPDATE_METRICS --> END
```

## 3. Database Design Diagram

```mermaid
erDiagram
    TRANSACTION {
        string transaction_id PK
        string account_id FK
        string recipient_account_id FK
        decimal amount
        datetime timestamp
        string status
        boolean is_fraudulent
        string description
        datetime created_at
        datetime updated_at
    }
    
    ACCOUNT {
        string account_id PK
        string account_name
        string account_type
        string email
        decimal risk_score
        datetime created_at
        boolean is_active
    }
    
    FRAUDULENT_TRANSACTION {
        bigint id PK
        string transaction_id FK
        string risk_level
        string detection_reason
        datetime detected_at
        string action_taken
        decimal confidence_score
    }
    
    RISK_REASON {
        bigint id PK
        string transaction_id FK
        string reason_code
        string reason_description
        decimal risk_score
        string rule_name
    }
    
    TRANSACTION ||--o{ FRAUDULENT_TRANSACTION : "detected as"
    TRANSACTION ||--o{ RISK_REASON : "has reasons"
    ACCOUNT ||--o{ TRANSACTION : "initiates"
    ACCOUNT ||--o{ TRANSACTION : "receives"
```

## 4. Deployment Architecture Diagram

### 4.1 Kubernetes Deployment Architecture

```mermaid
graph TB
    subgraph "Kubernetes Cluster"
        subgraph "Ingress Layer"
            NGINX[Nginx Ingress]
            CERT[Cert Manager]
        end
        
        subgraph "Application Layer"
            POD1[Fraud Detection Pod-1]
            POD2[Fraud Detection Pod-2]
            POD3[Fraud Detection Pod-N]
            HPA[HPA Controller]
        end
        
        subgraph "Data Layer"
            MYSQL_SVC[MySQL Service]
            REDIS_SVC[Redis Service]
            MQ_SVC[RocketMQ Service]
        end
        
        subgraph "Configuration Layer"
            CONFIG[ConfigMap]
            SECRET[Secret]
            PVC[PersistentVolume]
        end
        
        subgraph "Monitoring Layer"
            PROMETHEUS[Prometheus]
            GRAFANA[Grafana]
            ALERTMANAGER[AlertManager]
        end
    end
    
    NGINX --> POD1
    NGINX --> POD2
    NGINX --> POD3
    
    HPA -.-> POD1
    HPA -.-> POD2
    HPA -.-> POD3
    
    POD1 --> MYSQL_SVC
    POD1 -.-> REDIS_SVC
    POD1 --> MQ_SVC
    
    POD2 --> MYSQL_SVC
    POD2 -.-> REDIS_SVC
    POD2 --> MQ_SVC
    
    POD3 --> MYSQL_SVC
    POD3 -.-> REDIS_SVC
    POD3 --> MQ_SVC
    
    CONFIG -.-> POD1
    CONFIG -.-> POD2
    CONFIG -.-> POD3
    
    SECRET -.-> POD1
    SECRET -.-> POD2
    SECRET -.-> POD3
    
    MYSQL_SVC --> PVC
    REDIS_SVC --> PVC
    MQ_SVC --> PVC
    
    PROMETHEUS -.-> POD1
    PROMETHEUS -.-> POD2
    PROMETHEUS -.-> POD3
    
    PROMETHEUS --> GRAFANA
    PROMETHEUS --> ALERTMANAGER
```

### 4.2 Multi-Environment Deployment Architecture

```mermaid
graph LR
    subgraph "Development Environment"
        DEV_K8S[K8s Cluster]
        DEV_DB[(Development Database)]
        DEV_REDIS[(Development Redis)]
    end
    
    subgraph "Test Environment"
        TEST_K8S[K8s Cluster]
        TEST_DB[(Test Database)]
        TEST_REDIS[(Test Redis)]
    end
    
    subgraph "Staging Environment"
        STAGE_K8S[K8s Cluster]
        STAGE_DB[(Staging Database)]
        STAGE_REDIS[(Staging Redis)]
    end
    
    subgraph "Production Environment"
        PROD_K8S[K8s Cluster]
        PROD_DB[(Production Database Master-Slave)]
        PROD_REDIS[(Production Redis Cluster)]
        PROD_BACKUP[(Backup Storage)]
    end
    
    DEV_K8S --> DEV_DB
    DEV_K8S -.-> DEV_REDIS
    
    TEST_K8S --> TEST_DB
    TEST_K8S -.-> TEST_REDIS
    
    STAGE_K8S --> STAGE_DB
    STAGE_K8S -.-> STAGE_REDIS
    
    PROD_K8S --> PROD_DB
    PROD_K8S -.-> PROD_REDIS
    PROD_DB -.-> PROD_BACKUP
```

## 5. Monitoring Architecture Diagram

### 5.1 Monitoring Technology Stack

```mermaid
graph TB
    subgraph "Data Sources"
        APP[Application Metrics]
        INFRA[Infrastructure Metrics]
        BUSINESS[Business Metrics]
        LOGS[Log Data]
    end
    
    subgraph "Collection Layer"
        PROMETHEUS[Prometheus]
        FLUENTD[Fluentd]
        JAEGER[Jaeger]
    end
    
    subgraph "Storage Layer"
        TSDB[(Time Series Database)]
        ES[(Elasticsearch)]
        JAEGER_DB[(Jaeger Storage)]
    end
    
    subgraph "Visualization Layer"
        GRAFANA[Grafana]
        KIBANA[Kibana]
        JAEGER_UI[Jaeger UI]
    end
    
    subgraph "Alerting Layer"
        ALERTMANAGER[AlertManager]
        EMAIL[Email Notification]
        SLACK[Slack Notification]
    end
    
    APP --> PROMETHEUS
    INFRA --> PROMETHEUS
    BUSINESS --> PROMETHEUS
    LOGS --> FLUENTD
    
    PROMETHEUS --> TSDB
    FLUENTD --> ES
    JAEGER --> JAEGER_DB
    
    TSDB --> GRAFANA
    ES --> KIBANA
    JAEGER_DB --> JAEGER_UI
    
    GRAFANA --> ALERTMANAGER
    ALERTMANAGER --> EMAIL
    ALERTMANAGER --> SLACK
```

## 6. Security Architecture Diagram

### 6.1 Multi-Layer Security Protection

```mermaid
graph TB
    subgraph "Network Security Layer"
        WAF[Web Application Firewall]
        DDOS[DDoS Protection]
        CDN_SEC[CDN Security]
    end
    
    subgraph "Application Security Layer"
        JWT[JWT Authentication]
        RBAC[Role-Based Access Control]
        INPUT_VAL[Input Validation]
        RATE_LIMIT[Rate Limiting]
    end
    
    subgraph "Data Security Layer"
        TLS[TLS Encryption]
        AES[Data Encryption]
        MASK[Data Masking]
        BACKUP_ENC[Backup Encryption]
    end
    
    subgraph "Infrastructure Security Layer"
        K8S_RBAC[K8s RBAC]
        NET_POL[Network Policies]
        POD_SEC[Pod Security]
        SECRET_MGT[Secret Management]
    end
    
    WAF --> JWT
    DDOS --> JWT
    CDN_SEC --> JWT
    
    JWT --> RBAC
    RBAC --> INPUT_VAL
    INPUT_VAL --> RATE_LIMIT
    
    RATE_LIMIT --> TLS
    TLS --> AES
    AES --> MASK
    MASK --> BACKUP_ENC
    
    BACKUP_ENC --> K8S_RBAC
    K8S_RBAC --> NET_POL
    NET_POL --> POD_SEC
    POD_SEC --> SECRET_MGT
```

## 7. Design Decision Explanations

### 7.1 Key Architectural Decisions

#### Decision 1: Monolithic Architecture vs Microservices Architecture
**Choice**: Monolithic Architecture (with modular design)
**Rationale**: 
- Small team size, monolithic architecture is easier to manage
- Initial business complexity is not high
- Deployment and debugging are simpler
- Reserve space for future microservices migration

#### Decision 2: Database Selection
**Choice**: MySQL 8.0
**Rationale**:
- ACID transaction properties meet financial-grade requirements
- Mature master-slave replication solution
- Rich operational tool support
- High team familiarity

#### Decision 3: Caching Strategy
**Choice**: Optional Redis caching
**Rationale**:
- Performance optimization when enabled
- System can operate without caching for simplicity
- Configurable based on deployment requirements
- Reduces database load in high-traffic scenarios

#### Decision 4: Fraud Detection Solution
**Choice**: Rule-based detection engine
**Rationale**:
- Simple implementation, easy to understand and maintain
- Transparent rules, convenient for audit compliance
- Fast response speed, meets real-time requirements
- Reserve interface for future ML model integration

#### Decision 5: Container Orchestration Platform
**Choice**: Kubernetes
**Rationale**:
- Cloud-native standard, supports multi-cloud deployment
- Automatic scaling and fault recovery
- Rich ecosystem
- Declarative configuration management

### 7.2 Technology Selection Comparison

| Technology Domain | Candidate Solutions | Selected Solution | Selection Rationale |
|-------------------|-------------------|------------------|-------------------|
| Application Framework | Spring Boot vs Quarkus | Spring Boot | Mature ecosystem, team familiarity |
| Database | MySQL vs PostgreSQL | MySQL | Rich operational experience, complete tools |
| Cache | Redis vs Hazelcast vs None | Redis (Optional) | Excellent performance when needed, system works without it |
| Message Queue | RocketMQ vs Kafka | RocketMQ | Transactional message support, simple operations |
| Monitoring | Prometheus vs InfluxDB | Prometheus | Native K8s support, complete ecosystem |

---

**Document Version**: v1.0.0  
**Last Updated**: 2025-08-30  
**Maintainer**: Kevin Huang