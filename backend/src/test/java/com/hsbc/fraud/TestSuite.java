package com.hsbc.fraud;

import com.hsbc.fraud.controller.TransactionControllerTest;
import com.hsbc.fraud.integration.LoggingIntegrationTest;
import com.hsbc.fraud.integration.MessageQueueIntegrationTest;
import com.hsbc.fraud.resilience.ResilienceTest;
import com.hsbc.fraud.service.FraudDetectionServiceIntegrationTest;
import com.hsbc.fraud.service.TransactionServiceIntegrationTest;
import com.hsbc.fraud.service.impl.FraudDetectionServiceImplTest;
import com.hsbc.fraud.service.impl.TransactionServiceImplTest;
import com.hsbc.fraud.simulation.FraudSimulationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
    // Unit tests
    FraudDetectionServiceImplTest.class,
    TransactionServiceImplTest.class,
    TransactionControllerTest.class,
    
    // Integration tests
    FraudDetectionServiceIntegrationTest.class,
    TransactionServiceIntegrationTest.class,
    MessageQueueIntegrationTest.class,
    LoggingIntegrationTest.class,
    
    // Resilience tests
    ResilienceTest.class,
    
    // Fraud simulation tests
    FraudSimulationTest.class
})
@DisplayName("Fraud Detection System Test Suite")
public class TestSuite {
    // Test suite class for organizing and running all tests
}