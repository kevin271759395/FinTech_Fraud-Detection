package com.hsbc.fraud.config;

import com.hsbc.fraud.integration.MessageQueueService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

@TestConfiguration
@Profile("test")
public class ResilienceTestConfiguration {

    @Bean
    @Primary
    public MessageQueueService messageQueueService() {
        return Mockito.mock(MessageQueueService.class);
    }
}