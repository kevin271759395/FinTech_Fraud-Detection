# 🛡️ Resilience Testing Guide

## Overview

Resilience testing validates the system's ability to maintain stable operation and recover quickly when facing various failures, stress conditions, and exceptional situations. This guide provides detailed instructions on how to execute and analyze resilience tests for the HSBC Real-Time Fraud Detection System.

## 🎯 Testing Objectives

### 1. System Stability Validation
- Verify system stability under high concurrency scenarios
- Test reliability of asynchronous processing mechanisms
- Evaluate system's exception recovery capabilities

### 2. Performance Boundary Testing
- Determine system's concurrent processing limits
- Test system behavior under resource exhaustion
- Verify system's graceful degradation capabilities

### 3. Failure Recovery Capabilities
- Test service recovery after Pod restarts
- Verify database reconnection mechanisms after connection interruption
- Evaluate processing strategies during message queue failures

## 🧪 Test Scenarios

### Scenario 1: High Concurrency Processing Test
```bash
# Execute 50 concurrent transaction processing requests
./scripts/test.sh resilience
```

**Test Content:**
- 50 concurrent transaction requests
- Verify thread safety
- Check resource contention situations
- Evaluate response time distribution

**Success Criteria:**
- ✅ At least 45 requests processed successfully (90% success rate)
- ✅ Total processing time < 30 seconds
- ✅ Exception count < 5

### Scenario 2: Asynchronous Processing Resilience Test
```bash
# Test reliable completion of asynchronous tasks
mvn test -Dtest="ResilienceTest#asyncProcessing_ShouldWorkCorrectly"
```

**Test Content:**
- 10 asynchronous transaction processing tasks
- Verify asynchronous task scheduling
- Check timeout handling mechanisms
- Evaluate resource management effectiveness

**Success Criteria:**
- ✅ All asynchronous tasks complete within 12 seconds
- ✅ No task abnormal termination
- ✅ Correct transaction ID matching

### Scenario 3: Exception Recovery Capability Test
```bash
# Test system recovery from various exceptions
mvn test -Dtest="ResilienceTest#service_ShouldRecoverFromExceptions"
```

**Test Content:**
- Simulate invalid transaction ID exceptions
- Simulate invalid amount exceptions
- Test service recovery after exceptions
- Verify data consistency

**Success Criteria:**
- ✅ Success processing rate > 50%
- ✅ Exception count < 50% of total requests
- ✅ Service can recover normally after exceptions

### Scenario 4: Asynchronous Logging Resilience Test
```bash
# Test processing capability for large volume log recording
mvn test -Dtest="ResilienceTest#asyncLogging_ShouldWorkCorrectly"
```

**Test Content:**
- 100 asynchronous log recording tasks
- Verify logging system stability
- Test batch processing capabilities
- Check memory usage

**Success Criteria:**
- ✅ All logging tasks complete within 8 seconds
- ✅ No task abnormal completion
- ✅ Log record integrity

## 🚀 Executing Resilience Tests

### Method 1: Using Test Scripts (Recommended)
```bash
cd backend

# Execute complete resilience test suite
./scripts/test.sh resilience

# Execute all tests including resilience tests
./scripts/test.sh all
```

### Method 2: Direct Maven Execution
```bash
cd backend

# Execute resilience test class
mvn test -Dtest="ResilienceTest" -Dspring.profiles.active=test

# Execute specific resilience test method
mvn test -Dtest="ResilienceTest#service_ShouldHandleConcurrentRequests"
```

### Method 3: IDE Execution
1. Open `ResilienceTest.java`
2. Right-click and select "Run ResilienceTest"
3. Or run specific test methods

## 📊 Test Report Analysis

### 1. Console Output Analysis
```
Concurrent test completed - Successfully processed: 48/50, Duration: 15234ms
Asynchronous processing test completed - Successfully processed 10 async tasks
Exception recovery test completed - Successfully processed: 12, Caught exceptions: 8
Asynchronous logging test completed - Successfully processed 100 logging tasks
```

### 2. Test Report Files
After execution, the following reports will be generated:

- **Resilience Test Summary**: `target/resilience-reports/resilience-test-summary.md`
- **JaCoCo Coverage**: `target/site/jacoco/index.html`
- **Surefire Test Results**: `target/surefire-reports/`
- **Comprehensive Test Report**: `target/comprehensive-reports/test-summary.html`

### 3. Key Metrics Interpretation

#### Concurrent Processing Metrics
- **Success Rate**: Should be ≥ 90%
- **Average Response Time**: Should be < 600ms
- **Exception Rate**: Should be < 10%

#### Asynchronous Processing Metrics
- **Task Completion Rate**: Should be = 100%
- **Timeout Task Count**: Should be = 0
- **Average Execution Time**: Monitor trends

#### Exception Recovery Metrics
- **Recovery Success Rate**: Should be > 50%
- **Recovery Time**: Should be < 5 seconds
- **Data Consistency**: Should maintain 100%

## 🔧 Troubleshooting

### Common Issue 1: Spring Context Loading Failure
```
Error: Failed to load ApplicationContext
```

**Solution:**
```bash
# Ensure test configuration is correct
ls src/test/java/com/hsbc/fraud/config/TestConfiguration.java

# Check test profile
grep -r "test" src/test/resources/
```

### Common Issue 2: Concurrent Test Timeout
```
Error: CompletableFuture timeout
```

**Solution:**
```bash
# Increase JVM memory
export MAVEN_OPTS="-Xmx2g -XX:MaxPermSize=256m"

# Adjust test timeout
mvn test -Dtest.timeout=120
```

### Common Issue 3: Database Connection Problems
```
Error: Connection refused
```

**Solution:**
```bash
# Start test database
cd database
docker-compose up -d

# Check connection
mvn test -Dtest="*IntegrationTest"
```

## 📈 Performance Benchmarks

### Benchmark Configuration
- **Test Environment**: Spring Boot Test Profile
- **JVM Settings**: -Xmx2g -XX:+UseG1GC
- **Concurrent Threads**: 10 thread pool
- **Test Data**: Simulated transaction data

### Expected Performance Metrics

| Test Scenario | Expected Success Rate | Expected Response Time | Expected Throughput |
|---------------|----------------------|----------------------|-------------------|
| Concurrent Processing | ≥ 90% | < 30 seconds | > 1.5 TPS |
| Asynchronous Processing | 100% | < 12 seconds | > 0.8 TPS |
| Exception Recovery | > 50% | < 30 seconds | > 0.4 TPS |
| Log Processing | 100% | < 8 seconds | > 12 TPS |

## 🎯 Continuous Improvement

### 1. Regular Execution
```bash
# Set up cron job to execute resilience tests daily
0 2 * * * cd /path/to/project && ./scripts/test.sh resilience
```

### 2. Monitoring Integration
- Integrate Prometheus metrics collection
- Set up Grafana dashboards
- Configure alert rules

### 3. Test Extension
- Add more failure scenarios
- Simulate network partitions
- Test database failover

## 📋 Checklist

Before executing resilience tests, please confirm:

- [ ] Test environment is properly configured
- [ ] Database service is running normally
- [ ] JVM memory settings are sufficient
- [ ] Test data is prepared
- [ ] Monitoring system is enabled
- [ ] Log level is set to INFO or DEBUG

After executing resilience tests, please check:

- [ ] All test cases have been executed
- [ ] Test reports have been generated
- [ ] Key metrics meet expectations
- [ ] Exception logs have been analyzed
- [ ] Performance data has been recorded
- [ ] Improvement recommendations have been compiled

---

**Note**: Resilience testing may put some pressure on the system. It is recommended to execute in non-production environments. Before executing in production environments, ensure adequate monitoring and rollback mechanisms are in place.