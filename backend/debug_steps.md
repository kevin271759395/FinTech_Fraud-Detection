# Debugging 404 Error Steps

## 1. Check Application Status
```bash
# Confirm the application is running
curl http://localhost:8080/actuator/health
```

## 2. Check JWT Token Permissions
Your JWT token should contain correct role information after decoding. You can decode your token at https://jwt.io to check.

## 3. Check Database
Connect to MySQL database and execute:
```sql
USE hsbc_fraud_detection;
SELECT * FROM transaction WHERE transaction_id = '1';
```

## 4. Test Other Endpoints
```bash
# Test public endpoint
curl http://localhost:8080/api/test/public

# Test authentication endpoint
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"your_password"}'
```

## 5. Create Test Transaction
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

## 6. Check Application Logs
Look at the console output for error messages, particularly pay attention to:
- Database connection errors
- JWT parsing errors
- Permission validation errors