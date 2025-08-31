# 实时欺诈检测系统 (Real-Time Fraud Detection System)

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)]()
[![Coverage](https://img.shields.io/badge/coverage-40%25-orange.svg)](./backend/docs/Jacoco_Test_Report/index.html)
[![Java](https://img.shields.io/badge/Java-11-orange.svg)](https://openjdk.java.net/projects/jdk/11/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green.svg)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.2.37-green.svg)](https://vuejs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-6.2+-red.svg)](https://redis.io/)
[![RocketMQ](https://img.shields.io/badge/RocketMQ-5.0-orange.svg)](https://rocketmq.apache.org/)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-1.20+-blue.svg)](https://kubernetes.io/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)]()

基于Java Spring Boot + Vue.js构建的云原生实时欺诈检测系统，支持高可用性和可扩展性的Kubernetes部署，集成RocketMQ消息队列和阿里云日志服务。

## 🏗️ 系统架构

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   负载均衡器     │    │   Ingress       │    │   API网关       │
│   (External)    │────│   Controller    │────│   (Optional)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │
                    ┌───────────┴───────────┐
                    │                       │
            ┌───────▼────────┐    ┌────────▼────────┐
            │ 欺诈检测服务1   │    │ 欺诈检测服务N   │
            │ (Pod 1)        │    │ (Pod N)         │
            └───────┬────────┘    └────────┬────────┘
                    │                      │
            ┌───────┴──────────────────────┴───────┐
            │                                      │
    ┌───────▼────────┐  ┌────────────┐  ┌────────▼────────┐
    │     MySQL      │  │  RocketMQ  │  │ 阿里云日志服务   │
    │   数据库       │  │   消息队列  │  │ (Log Service)   │
    └────────────────┘  └────────────┘  └─────────────────┘
                    │
            ┌───────▼────────┐
            │     Redis      │
            │ 缓存 (可选)     │
            └────────────────┘
```

## 🚀 核心功能

### 后端服务 (Backend)
- **实时欺诈检测**: 基于规则的检测引擎，支持可配置阈值
- **高可用性**: Kubernetes部署，支持自动扩缩容 (HPA)
- **云原生**: 支持多云平台 (AWS EKS, GCP GKE, 阿里云ACK)
- **监控观测**: Prometheus指标、健康检查、分布式追踪
- **安全性**: JWT认证、Spring Security、RBAC
- **消息队列**: RocketMQ异步处理和事务消息
- **分布式日志**: 阿里云日志服务集成
- **可选缓存**: Redis缓存优化性能
- **数据持久化**: MySQL 8.0 主从复制

### 前端应用 (Frontend)
- **现代化界面**: Vue.js 3.2.37 + Webpack 5
- **响应式设计**: 支持多设备访问
- **实时数据**: Chart.js 数据可视化
- **国际化**: 中英文双语支持
- **路由管理**: Vue Router 4.0
- **API集成**: Axios HTTP客户端

### 数据库设计 (Database)
- **完整的数据模型**: 交易、账户、欺诈记录、风险原因
- **数据初始化**: 自动创建表结构和测试数据
- **Docker支持**: 容器化数据库部署

## 📋 系统要求

### 开发环境
- **Java**: 11+ (OpenJDK推荐)
- **Maven**: 3.6+ (构建工具)
- **Node.js**: 14+ (前端构建)
- **Docker**: 20.10+ (容器化)
- **MySQL**: 8.0+ (数据库)
- **Redis**: 6.2+ (可选缓存)

### 生产环境
- **Kubernetes**: 1.20+ (容器编排)
- **Helm**: 3.0+ (包管理)
- **计算资源**: 至少3个节点，每节点4CPU/8GB内存
- **存储**: 支持动态卷供应
- **网络**: 支持LoadBalancer或Ingress

### 云服务依赖
- **RocketMQ**: 消息队列服务
- **阿里云日志服务**: 分布式日志收集
- **监控服务**: Prometheus + Grafana (可选)

## 🛠️ 快速开始

### 1. 本地开发部署

#### 步骤1: 克隆项目
```bash
git clone <repository-url>
cd HSBC
```

#### 步骤2: 启动数据库服务
```bash
cd database
docker-compose up -d

# 验证数据库启动
docker-compose ps
```

#### 步骤3: 构建并运行后端服务
```bash
cd ../backend

# 构建项目
./scripts/build.sh

# 运行测试 (可选)
./scripts/test.sh all

# 启动应用
mvn spring-boot:run

# 或使用批处理文件 (Windows)
# run.bat
```

#### 步骤4: 启动前端服务
```bash
cd ../frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 或构建生产版本
npm run build
```

#### 步骤5: 验证部署
```bash
# 检查后端健康状态
curl http://localhost:8080/actuator/health

# 访问API文档
open http://localhost:8080/swagger-ui.html

# 访问前端应用
open http://localhost:8081
```

### 2. Kubernetes生产部署

#### 步骤1: 构建并推送镜像
```bash
cd backend

# 设置镜像仓库
export REGISTRY=your-registry.com
export PUSH_IMAGE=true

# 构建并推送镜像
./scripts/build.sh v1.0.0
```

#### 步骤2: 准备Kubernetes环境
```bash
# 创建命名空间
kubectl create namespace fraud-detection

# 创建配置和密钥
kubectl create secret generic fraud-detection-secrets \
  --from-literal=db-password=your-db-password \
  --from-literal=jwt-secret=your-jwt-secret \
  -n fraud-detection
```

#### 步骤3: 使用Helm部署
```bash
# 开发环境
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --values ./helm/fraud-detection/values-dev.yaml

# 生产环境
helm install fraud-detection ./helm/fraud-detection \
  --namespace fraud-detection \
  --values ./helm/fraud-detection/values-prod.yaml \
  --set image.tag=v1.0.0 \
  --set replicaCount=3
```

#### 步骤4: 验证部署
```bash
# 检查Pod状态
kubectl get pods -n fraud-detection

# 检查服务状态
kubectl get svc -n fraud-detection

# 检查Ingress
kubectl get ingress -n fraud-detection

# 查看应用日志
kubectl logs -f deployment/fraud-detection -n fraud-detection
```

## 🔧 配置说明

### 环境变量

| 变量名 | 描述 | 默认值 |
|--------|------|--------|
| `FRAUD_AMOUNT_THRESHOLD` | 欺诈检测金额阈值 | `10000.0` |
| `FRAUD_SUSPICIOUS_ACCOUNTS` | 可疑账户列表(逗号分隔) | `SUSP001,SUSP002,SUSP003` |
| `DB_HOST` | 数据库主机 | `mysql-service` |
| `DB_USERNAME` | 数据库用户名 | `fraud_user` |
| `DB_PASSWORD` | 数据库密码 | `fraud_password` |
| `ROCKETMQ_ENABLED` | 启用RocketMQ | `true` |
| `REDIS_ENABLED` | 启用Redis缓存 | `false` |
| `REDIS_HOST` | Redis服务器地址 | `localhost` |
| `REDIS_PORT` | Redis端口 | `6379` |
| `REDIS_PASSWORD` | Redis密码 | `` |
| `ALIYUN_LOG_ENDPOINT` | 阿里云日志服务端点 | `cn-shenzhen.log.aliyuncs.com` |
| `ALIYUN_LOG_PROJECT` | 阿里云日志项目 | `log-services-fraud-detection` |
| `JWT_SECRET` | JWT签名密钥 | `mySecretKeyForFraudDetection` |

### Redis缓存配置 (可选)

系统支持可选的Redis缓存来优化性能：

**启用Redis时** (`REDIS_ENABLED=true`):
- 账户信息缓存，提高查询速度
- 风险原因缓存，减少数据库查询
- 高负载下显著提升性能
- 自动缓存失效和更新

**禁用Redis时** (`REDIS_ENABLED=false`):
- 系统直接访问数据库
- 部署更简单，无需额外基础设施
- 适合开发环境和低流量场景
- 功能完全正常，无性能影响

### 欺诈检测规则

系统实现以下检测规则：

1. **金额阈值检测**: 超过配置阈值(默认10000)的交易被标记为可疑
2. **可疑账户检测**: 涉及预定义可疑账户(SUSP001,SUSP002,SUSP003)的交易
3. **频率检测**: 短时间内大量交易的异常模式检测
4. **可扩展规则**: 支持通过配置添加更多检测规则

## 📊 API文档

### 认证接口

```bash
# 登录获取JWT令牌(简化处理，预制用户，正式应用时应具有完整的RBAC和SSO)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}'
```

### 交易处理接口

```bash
# 处理交易
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "ACC001",
    "recipientAccountId": "ACC002",
    "amount": 5000,
    "description": "服务费用支付"
  }'

# 查询交易
curl -X GET http://localhost:8080/api/transactions/{id} \
  -H "Authorization: Bearer <JWT_TOKEN>"

# 查询欺诈交易
curl -X GET http://localhost:8080/api/transactions/fraudulent \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

### 健康检查

```bash
# 应用健康状态
curl http://localhost:8080/actuator/health

# 就绪探针
curl http://localhost:8080/actuator/health/readiness

# 存活探针
curl http://localhost:8080/actuator/health/liveness

# Prometheus指标
curl http://localhost:8080/actuator/prometheus
```

## 🧪 测试指南

### 运行测试

#### Linux/macOS环境
```bash
cd backend

# 单元测试
./scripts/test.sh unit

# 集成测试
./scripts/test.sh integration

# API测试
./scripts/test.sh api

# 负载测试
./scripts/test.sh load

# 弹性测试
./scripts/test.sh resilience

# 运行所有测试
./scripts/test.sh all
```

#### Windows环境
```cmd
cd backend

# 运行所有测试
run_test.bat

# 运行弹性测试
run_resilience_test.bat

# 直接使用Maven
mvn test
mvn verify
```

#### 测试报告位置
- **JaCoCo覆盖率**: `target/site/jacoco/index.html`
- **Surefire报告**: `target/surefire-reports/`
- **弹性测试报告**: `target/resilience-reports/`
- **综合测试报告**: `target/comprehensive-reports/test-summary.html`

### 测试覆盖率

当前测试覆盖率 (基于JaCoCo报告)：
- **指令覆盖率**: 40% (867/2121)
- **分支覆盖率**: 11% (10/88)
- **复杂度覆盖率**: 45% (99/219)
- **行覆盖率**: 41% (237/579)
- **方法覆盖率**: 54% (95/175)
- **类覆盖率**: 84% (26/31)

**各模块覆盖率详情**:
- `service.impl`: 67% (最高覆盖率)
- `config`: 81% (配置类)
- `model`: 41% (数据模型)
- `controller`: 10% (需要改进)
- `integration`: 11% (需要改进)

详细报告: [JaCoCo测试覆盖率报告](./backend/docs/Jacoco_Test_Report/index.html)

##### 欺诈交易模拟测试

#### 获取认证令牌
```bash
# 登录获取JWT令牌
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"password"}' | \
  jq -r '.token')

echo "JWT Token: $TOKEN"
```

#### 测试场景1: 正常交易 (应该通过)
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "ACC001",
    "recipientAccountId": "ACC002",
    "amount": 1000,
    "description": "正常交易测试"
  }'
```

#### 测试场景2: 高金额交易 (应该被标记为欺诈)
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "ACC001",
    "recipientAccountId": "ACC002",
    "amount": 15000,
    "description": "高金额交易测试"
  }'
```

#### 测试场景3: 可疑账户交易 (应该被标记为欺诈)
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": "SUSP001",
    "recipientAccountId": "ACC002",
    "amount": 5000,
    "description": "可疑账户交易测试"
  }'
```

#### 查询欺诈交易记录
```bash
# 查询所有欺诈交易
curl -X GET http://localhost:8080/api/transactions/fraudulent \
  -H "Authorization: Bearer $TOKEN"

# 查询特定交易详情
curl -X GET http://localhost:8080/api/transactions/{transactionId} \
  -H "Authorization: Bearer $TOKEN"
```

#### 使用测试脚本
```bash
# 运行完整的API测试套件
cd backend
./scripts/test.sh api

# 或使用Windows批处理
run_test.bat api
```

## 📈 监控和观测

### 健康检查端点

应用提供完整的健康检查和监控端点：

```bash
# 应用健康状态
curl http://localhost:8080/actuator/health

# 详细健康信息
curl http://localhost:8080/actuator/health/liveness
curl http://localhost:8080/actuator/health/readiness

# Prometheus指标
curl http://localhost:8080/actuator/prometheus

# 应用信息
curl http://localhost:8080/actuator/info
```

### 自定义业务指标

应用暴露以下自定义指标：

- `fraud.transactions.processed` - 处理的交易总数
- `fraud.transactions.fraudulent` - 检测到的欺诈交易数
- `fraud.transactions.normal` - 正常交易数
- `fraud.transactions.processing.time` - 交易处理时间
- `fraud.detection.time` - 欺诈检测时间
- `fraud.cache.hit.ratio` - 缓存命中率 (Redis启用时)
- `fraud.queue.message.count` - 消息队列消息数量

### 日志格式

结构化日志，支持分布式追踪：

```json
{
  "timestamp": "2024-01-01T12:00:00.000Z",
  "level": "INFO",
  "traceId": "abc123",
  "spanId": "def456",
  "logger": "com.hsbc.fraud.service.TransactionService",
  "message": "交易处理成功",
  "transactionId": "TXN001"
}
```

## 🔒 安全特性

### 认证授权
- JWT令牌认证
- 基于角色的访问控制(RBAC)
- Spring Security安全端点

### 网络安全
- Kubernetes网络策略
- 外部通信TLS加密
- 服务网格集成就绪

### 密钥管理
- Kubernetes Secrets敏感数据
- 环境变量注入
- 外部密钥管理集成就绪

## 🚀 部署选项

### 开发环境
```bash
helm install fraud-detection ./backend/helm/fraud-detection \
  --values ./backend/helm/fraud-detection/values-dev.yaml
```

### 生产环境
```bash
helm install fraud-detection ./backend/helm/fraud-detection \
  --values ./backend/helm/fraud-detection/values-prod.yaml \
  --set image.tag=v1.0.0 \
  --set replicaCount=5
```

### 云平台特定部署

#### AWS EKS部署
```bash
# 创建EKS集群
eksctl create cluster --name fraud-detection --region us-west-2

# 部署应用
helm install fraud-detection ./backend/helm/fraud-detection \
  --namespace fraud-detection \
  --set ingress.className=alb \
  --set ingress.annotations."kubernetes\.io/ingress\.class"=alb \
  --set ingress.annotations."alb\.ingress\.kubernetes\.io/scheme"=internet-facing
```

#### Google GKE部署
```bash
# 创建GKE集群
gcloud container clusters create fraud-detection \
  --zone us-central1-a --num-nodes 3

# 部署应用
helm install fraud-detection ./backend/helm/fraud-detection \
  --namespace fraud-detection \
  --set ingress.className=gce
```

#### 阿里云ACK部署
```bash
# 部署应用
helm install fraud-detection ./backend/helm/fraud-detection \
  --namespace fraud-detection \
  --set ingress.className=nginx \
  --set ingress.annotations."service\.beta\.kubernetes\.io/alibaba-cloud-loadbalancer-spec"=slb.s1.small \
  --set rocketmq.enabled=true \
  --set aliyunLog.enabled=true
```

#### 本地Kubernetes (minikube/kind)
```bash
# 启动minikube
minikube start --cpus=4 --memory=8192

# 启用Ingress
minikube addons enable ingress

# 部署应用
helm install fraud-detection ./backend/helm/fraud-detection \
  --namespace fraud-detection \
  --values ./backend/helm/fraud-detection/values-dev.yaml

# 获取访问地址
minikube service fraud-detection -n fraud-detection --url
```

## 🔧 故障排除

### 常见问题

1. **Pod启动失败**
   ```bash
   kubectl describe pod <pod-name>
   kubectl logs <pod-name>
   ```

2. **数据库连接问题**
   ```bash
   kubectl exec -it <pod-name> -- nc -zv mysql-service 3306
   ```

3. **高内存使用**
   ```bash
   kubectl top pods
   # 调整JVM设置
   ```

### 性能调优

1. **JVM设置**
   ```yaml
   env:
   - name: JAVA_OPTS
     value: "-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
   ```

2. **数据库连接池**
   ```yaml
   spring:
     datasource:
       hikari:
         maximum-pool-size: 20
         minimum-idle: 5
   ```

## 📚 文档资源

### 架构设计文档
- [系统架构文档 (中文)](./backend/docs/ARCHITECTURE_Chs.md)
- [系统架构文档 (英文)](./backend/docs/ARCHITECTURE.md)
- [系统架构图集 (中文)](./backend/docs/SYSTEM_ARCHITECTURE_DIAGRAMS_Chs.md)
- [系统架构图集 (英文)](./backend/docs/SYSTEM_ARCHITECTURE_DIAGRAMS.md)

### 部署运维文档
- [部署指南 (中文)](./backend/docs/DEPLOYMENT_Chs.md)
- [部署指南 (英文)](./backend/docs/DEPLOYMENT.md)
- [弹性测试指南 (中文)](./backend/docs/RESILIENCE_TEST_GUIDE_Chs.md)
- [弹性测试指南 (英文)](./backend/docs/RESILIENCE_TEST_GUIDE.md)

### 测试报告
- [JaCoCo测试覆盖率报告](./backend/docs/Jacoco_Test_Report/index.html)
- [弹性测试报告](./backend/docs/Resilience_Test_Report/)
- [测试覆盖率总结](./backend/docs/TEST_COVERAGE_REPORT.md)

### API和开发文档
- [API文档 (Swagger)](http://localhost:8080/swagger-ui.html)
- [数据库文档 (中文)](./database/README_Chs.md)
- [数据库文档 (英文)](./database/README.md)
- [前端开发文档](./frontend/readme.md)
- [调试步骤 (中文)](./backend/debug_steps_Chs.md)
- [调试步骤 (英文)](./backend/debug_steps.md)

### 项目总结
- [文档更新总结](./DOCUMENTATION_SUMMARY.md)
- [项目需求文档](./hsbc.md)

## 🤝 贡献指南

1. Fork项目仓库
2. 创建功能分支
3. 提交代码更改
4. 为新功能添加测试
5. 确保所有测试通过
6. 提交Pull Request

## 📄 许可证

本项目采用MIT许可证 - 详见 [LICENSE](LICENSE) 文件

## 🔧 故障排除

### 常见问题解决

#### 1. 后端服务启动问题
```bash
# 检查Java版本
java -version

# 检查Maven配置
mvn -version

# 清理并重新构建
mvn clean install

# 检查端口占用
netstat -an | grep 8080
```

#### 2. 数据库连接问题
```bash
# 检查数据库容器状态
docker-compose ps

# 查看数据库日志
docker-compose logs mysql

# 测试数据库连接
mysql -h localhost -P 3306 -u fraud_user -p
```

#### 3. 前端构建问题
```bash
# 清理node_modules
rm -rf node_modules package-lock.json
npm install

# 检查Node.js版本
node --version
npm --version
```

#### 4. Kubernetes部署问题
```bash
# 检查Pod状态
kubectl describe pod <pod-name> -n fraud-detection

# 查看Pod日志
kubectl logs <pod-name> -n fraud-detection

# 检查服务端点
kubectl get endpoints -n fraud-detection
```

### 性能优化建议

1. **JVM调优**:
   ```bash
   export JAVA_OPTS="-Xms1g -Xmx2g -XX:+UseG1GC"
   ```

2. **数据库优化**:
   - 启用查询缓存
   - 优化连接池配置
   - 定期分析慢查询

3. **Redis缓存**:
   - 生产环境建议启用Redis
   - 配置合适的TTL
   - 监控缓存命中率

## 📞 支持联系

如需支持和问题咨询：
- 在仓库中创建Issue
- 联系开发团队
- 查看上述故障排除指南
- 参考详细的文档资源

## 🏆 项目特色

- ✅ **完整的全栈解决方案**: 后端API + 前端界面 + 数据库设计
- ✅ **云原生架构**: Kubernetes + Docker + Helm
- ✅ **企业级安全**: JWT认证 + Spring Security + RBAC
- ✅ **高可用设计**: 主从复制 + 负载均衡 + 自动扩缩容
- ✅ **完善的监控**: Prometheus指标 + 健康检查 + 分布式日志
- ✅ **全面的测试**: 单元测试 + 集成测试 + 弹性测试
- ✅ **详细的文档**: 中英文双语 + 架构图 + 部署指南
- ✅ **灵活的配置**: 环境变量 + 可选组件 + 多云支持

---

**注意**: 这是一个演示项目，用于展示实时欺诈检测系统的设计和实现。在生产环境中使用前，请确保进行充分的安全评估和性能测试。

**版本**: v1.0.0 | **最后更新**: 2025-08-31 | **许可证**: MIT