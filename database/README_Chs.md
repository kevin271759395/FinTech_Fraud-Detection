# 数据库配置说明

## 文件说明

- `create_db.sql` - 创建数据库和用户
- `schema.sql` - 数据库表结构定义
- `init_data.sql` - 初始测试数据
- `docker-compose.yml` - Docker容器化部署配置

## 快速启动

### 使用Docker Compose（推荐）

```bash
# 启动数据库服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs mysql

# 停止服务
docker-compose down
```

### 手动执行SQL脚本

```bash
# 连接MySQL并执行脚本
mysql -u root -p < create_db.sql
mysql -u fraud_user -p hsbc_fraud_detection < schema.sql
mysql -u fraud_user -p hsbc_fraud_detection < init_data.sql
```

## 数据库连接信息

- **主机**: localhost
- **端口**: 3306
- **数据库**: hsbc_fraud_detection
- **用户名**: fraud_user
- **密码**: secure_password@fraud_hsbc

## 表结构说明

### account（账户表）
- 存储用户账户信息
- 包含唯一的account_id字段

### transaction（交易表）
- 存储所有交易记录
- 包含发送方和接收方账户ID
- 支持欺诈标记字段

### fraudulent_transaction（欺诈交易表）
- 存储被检测为欺诈的交易
- 关联到transaction表

### risk_reason（风险原因表）
- 存储交易的风险评估原因
- 支持多种风险类型分类

## 测试数据

初始数据包含：
- 6个测试账户（包括3个可疑账户）
- 5笔测试交易（包括2笔欺诈交易）
- 相应的风险原因记录

## 索引优化

数据库表已添加适当的索引以优化查询性能：
- account_id索引
- transaction_id索引
- timestamp索引
- is_fraudulent索引