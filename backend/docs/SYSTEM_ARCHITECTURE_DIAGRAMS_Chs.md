# 系统架构图集 (System Architecture Diagrams)

本文档包含实时欺诈检测系统的详细架构图和设计说明。

## 1. 总体系统架构图

### 1.1 高层架构视图

```mermaid
graph TB
    subgraph "用户层 (User Layer)"
        WEB[Web前端应用]
        MOBILE[移动端应用]
        API_CLIENT[第三方API客户端]
    end
    
    subgraph "接入层 (Access Layer)"
        CDN[CDN/WAF]
        LB[负载均衡器]
        GATEWAY[API网关]
    end
    
    subgraph "Kubernetes集群 (K8s Cluster)"
        subgraph "应用服务层 (Application Services)"
            FRAUD_SVC[欺诈检测服务]
            TRANS_SVC[交易处理服务]
            AUTH_SVC[认证授权服务]
            NOTIFY_SVC[通知服务]
        end
        
        subgraph "数据服务层 (Data Services)"
            MYSQL[(MySQL主从集群)]
            REDIS[(Redis集群 - 可选)]
            ROCKETMQ[RocketMQ集群]
        end
        
        subgraph "基础设施层 (Infrastructure)"
            INGRESS[Ingress控制器]
            HPA[水平Pod自动扩缩容]
            MONITORING[监控组件]
            LOGGING[日志组件]
        end
    end
    
    subgraph "外部服务 (External Services)"
        BANK_API[银行核心系统API]
        COMPLIANCE[合规系统]
        AUDIT[审计系统]
        CLOUD_LOG[阿里云日志服务]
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

## 2. 欺诈检测核心流程图

### 2.1 实时检测流程

```mermaid
flowchart TD
    START([接收交易请求]) --> AUTH{身份认证}
    AUTH -->|失败| REJECT_AUTH[拒绝：认证失败]
    AUTH -->|成功| VALIDATE{交易数据验证}
    
    VALIDATE -->|无效| REJECT_INVALID[拒绝：数据无效]
    VALIDATE -->|有效| CACHE_CHECK{查询缓存}
    
    CACHE_CHECK -->|命中| RULE_ENGINE[规则引擎检测]
    CACHE_CHECK -->|未命中| DB_QUERY[查询数据库]
    
    DB_QUERY --> REDIS_CHECK{Redis已启用?}
    REDIS_CHECK -->|是| UPDATE_CACHE[更新缓存]
    REDIS_CHECK -->|否| RULE_ENGINE
    UPDATE_CACHE --> RULE_ENGINE
    
    RULE_ENGINE --> AMOUNT_CHECK{金额检查}
    AMOUNT_CHECK -->|超阈值| FRAUD_DETECTED[标记为欺诈]
    AMOUNT_CHECK -->|正常| ACCOUNT_CHECK{账户检查}
    
    ACCOUNT_CHECK -->|可疑账户| FRAUD_DETECTED
    ACCOUNT_CHECK -->|正常账户| FREQUENCY_CHECK{频率检查}
    
    FREQUENCY_CHECK -->|高频异常| FRAUD_DETECTED
    FREQUENCY_CHECK -->|正常频率| PATTERN_CHECK{模式检查}
    
    PATTERN_CHECK -->|异常模式| FRAUD_DETECTED
    PATTERN_CHECK -->|正常模式| APPROVED[交易通过]
    
    FRAUD_DETECTED --> SAVE_FRAUD[保存欺诈记录]
    FRAUD_DETECTED --> SEND_ALERT[发送警报]
    FRAUD_DETECTED --> LOG_EVENT[记录事件]
    FRAUD_DETECTED --> BLOCK_TRANS[阻止交易]
    
    APPROVED --> SAVE_NORMAL[保存正常交易]
    APPROVED --> UPDATE_METRICS[更新指标]
    
    SAVE_FRAUD --> END([处理完成])
    SAVE_NORMAL --> END
    REJECT_AUTH --> END
    REJECT_INVALID --> END
    SEND_ALERT --> END
    LOG_EVENT --> END
    BLOCK_TRANS --> END
    UPDATE_METRICS --> END
```

## 3. 数据库设计图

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

## 4. 部署架构图

### 4.1 Kubernetes部署架构

```mermaid
graph TB
    subgraph "Kubernetes集群"
        subgraph "Ingress层"
            NGINX[Nginx Ingress]
            CERT[Cert Manager]
        end
        
        subgraph "应用层"
            POD1[欺诈检测Pod-1]
            POD2[欺诈检测Pod-2]
            POD3[欺诈检测Pod-N]
            HPA[HPA控制器]
        end
        
        subgraph "数据层"
            MYSQL_SVC[MySQL Service]
            REDIS_SVC[Redis Service]
            MQ_SVC[RocketMQ Service]
        end
        
        subgraph "配置层"
            CONFIG[ConfigMap]
            SECRET[Secret]
            PVC[PersistentVolume]
        end
        
        subgraph "监控层"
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

### 4.2 多环境部署架构

```mermaid
graph LR
    subgraph "开发环境 (Dev)"
        DEV_K8S[K8s集群]
        DEV_DB[(开发数据库)]
        DEV_REDIS[(开发Redis)]
    end
    
    subgraph "测试环境 (Test)"
        TEST_K8S[K8s集群]
        TEST_DB[(测试数据库)]
        TEST_REDIS[(测试Redis)]
    end
    
    subgraph "预生产环境 (Staging)"
        STAGE_K8S[K8s集群]
        STAGE_DB[(预生产数据库)]
        STAGE_REDIS[(预生产Redis)]
    end
    
    subgraph "生产环境 (Production)"
        PROD_K8S[K8s集群]
        PROD_DB[(生产数据库主从)]
        PROD_REDIS[(生产Redis集群)]
        PROD_BACKUP[(备份存储)]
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

## 5. 监控架构图

### 5.1 监控技术栈

```mermaid
graph TB
    subgraph "数据源"
        APP[应用指标]
        INFRA[基础设施指标]
        BUSINESS[业务指标]
        LOGS[日志数据]
    end
    
    subgraph "收集层"
        PROMETHEUS[Prometheus]
        FLUENTD[Fluentd]
        JAEGER[Jaeger]
    end
    
    subgraph "存储层"
        TSDB[(时序数据库)]
        ES[(Elasticsearch)]
        JAEGER_DB[(Jaeger存储)]
    end
    
    subgraph "可视化层"
        GRAFANA[Grafana]
        KIBANA[Kibana]
        JAEGER_UI[Jaeger UI]
    end
    
    subgraph "告警层"
        ALERTMANAGER[AlertManager]
        EMAIL[邮件通知]
        SLACK[Slack通知]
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

## 6. 安全架构图

### 6.1 多层安全防护

```mermaid
graph TB
    subgraph "网络安全层"
        WAF[Web应用防火墙]
        DDOS[DDoS防护]
        CDN_SEC[CDN安全]
    end
    
    subgraph "应用安全层"
        JWT[JWT认证]
        RBAC[角色访问控制]
        INPUT_VAL[输入验证]
        RATE_LIMIT[限流控制]
    end
    
    subgraph "数据安全层"
        TLS[TLS加密]
        AES[数据加密]
        MASK[数据脱敏]
        BACKUP_ENC[备份加密]
    end
    
    subgraph "基础设施安全层"
        K8S_RBAC[K8s RBAC]
        NET_POL[网络策略]
        POD_SEC[Pod安全]
        SECRET_MGT[密钥管理]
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

## 7. 设计决策说明

### 7.1 关键架构决策

#### 决策1: 单体架构 vs 微服务架构
**选择**: 单体架构（模块化设计）
**理由**: 
- 团队规模小，单体架构更易管理
- 初期业务复杂度不高
- 部署和调试更简单
- 为未来微服务迁移保留空间

#### 决策2: 数据库选择
**选择**: MySQL 8.0
**理由**:
- ACID事务特性，满足金融级要求
- 成熟的主从复制方案
- 丰富的运维工具支持
- 团队熟悉度高

#### 决策3: 缓存策略
**选择**: 可选Redis缓存
**理由**:
- 启用时提供性能优化
- 系统可在无缓存情况下简单运行
- 根据部署需求可配置
- 高流量场景下减少数据库负载

#### 决策4: 欺诈检测方案
**选择**: 基于规则的检测引擎
**理由**:
- 实现简单，易于理解维护
- 规则透明，便于审计合规
- 响应速度快，满足实时性要求
- 为后续ML模型集成预留接口

#### 决策5: 容器编排平台
**选择**: Kubernetes
**理由**:
- 云原生标准，支持多云部署
- 自动扩缩容和故障恢复
- 丰富的生态系统
- 声明式配置管理

### 7.2 技术选型对比

| 技术领域 | 候选方案 | 选择方案 | 选择理由 |
|---------|----------|----------|----------|
| 应用框架 | Spring Boot vs Quarkus | Spring Boot | 生态成熟，团队熟悉 |
| 数据库 | MySQL vs PostgreSQL | MySQL | 运维经验丰富，工具完善 |
| 缓存 | Redis vs Hazelcast vs 无 | Redis (可选) | 需要时性能优异，系统可无缓存运行 |
| 消息队列 | RocketMQ vs Kafka | RocketMQ | 事务消息支持，运维简单 |
| 监控 | Prometheus vs InfluxDB | Prometheus | K8s原生支持，生态完善 |

---

**文档版本**: v1.0.0  
**最后更新**: 2025-08-30  
**维护者**: Kevin Huang