# Database Configuration Guide

## File Descriptions

- `create_db.sql` - Create database and user
- `schema.sql` - Database table structure definitions
- `init_data.sql` - Initial test data
- `docker-compose.yml` - Docker containerized deployment configuration

## Quick Start

### Using Docker Compose (Recommended)

```bash
# Start database service
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs mysql

# Stop service
docker-compose down
```

### Manual SQL Script Execution

```bash
# Connect to MySQL and execute scripts
mysql -u root -p < create_db.sql
mysql -u fraud_user -p hsbc_fraud_detection < schema.sql
mysql -u fraud_user -p hsbc_fraud_detection < init_data.sql
```

## Database Connection Information

- **Host**: localhost
- **Port**: 3306
- **Database**: hsbc_fraud_detection
- **Username**: fraud_user
- **Password**: secure_password@fraud_hsbc

## Table Structure Description

### account (Account Table)
- Stores user account information
- Contains unique account_id field

### transaction (Transaction Table)
- Stores all transaction records
- Contains sender and recipient account IDs
- Supports fraud marking field

### fraudulent_transaction (Fraudulent Transaction Table)
- Stores transactions detected as fraudulent
- Links to transaction table

### risk_reason (Risk Reason Table)
- Stores risk assessment reasons for transactions
- Supports multiple risk type classifications

## Test Data

Initial data includes:
- 6 test accounts (including 3 suspicious accounts)
- 5 test transactions (including 2 fraudulent transactions)
- Corresponding risk reason records

## Index Optimization

Database tables have appropriate indexes added to optimize query performance:
- account_id index
- transaction_id index
- timestamp index
- is_fraudulent index