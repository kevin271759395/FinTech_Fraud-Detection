# 调试 404 错误的步骤

## 1. 检查应用程序状态
```bash
# 确认应用程序正在运行
curl http://localhost:8080/actuator/health
```

## 2. 检查JWT Token权限
你的JWT token解码后应该包含正确的角色信息。可以在 https://jwt.io 解码你的token检查。

## 3. 检查数据库
连接到MySQL数据库执行：
```sql
USE hsbc_fraud_detection;
SELECT * FROM transaction WHERE transaction_id = '1';
```

## 4. 测试其他端点
```bash
# 测试公开端点
curl http://localhost:8080/api/test/public

# 测试认证端点
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"your_password"}'
```

## 5. 创建测试交易
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "transactionId": "1",
    "accountId": "ACC001",
    "recipientAccountId": "ACC002", 
    "amount": 1000.00,
    "currency": "USD",
    "transactionType": "TRANSFER"
  }'
```

## 6. 检查应用程序日志
查看控制台输出中是否有错误信息，特别关注：
- 数据库连接错误
- JWT解析错误
- 权限验证错误