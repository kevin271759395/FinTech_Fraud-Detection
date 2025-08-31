package com.hsbc.fraud.integration;

import org.apache.rocketmq.client.apis.ClientConfiguration;
import org.apache.rocketmq.client.apis.ClientServiceProvider;
import org.apache.rocketmq.client.apis.producer.Producer;
import org.apache.rocketmq.client.apis.message.Message;
import org.apache.rocketmq.client.apis.consumer.ConsumeResult;
import org.apache.rocketmq.client.apis.consumer.MessageListener;
import org.apache.rocketmq.client.apis.consumer.PushConsumer;
import org.apache.rocketmq.client.apis.consumer.FilterExpression;
import org.apache.rocketmq.client.apis.consumer.FilterExpressionType;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.function.Consumer;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "rocketmq.enabled", havingValue = "true", matchIfMissing = false)
public class MessageQueueService {
    private static final Logger logger = LoggerFactory.getLogger(MessageQueueService.class);

    @Value("${rocketmq.name-server:localhost:9876}")
    //@Value("rmq-cn-lf64exvtf07.cn-shenzhen.rmq.aliyuncs.com:8080") //
    private String nameServer;
    
    @Value("${rocketmq.instance-id:rmq-cn-lf64exvtf07}")
    private String instanceId;

    @Value("${rocketmq.producer.topic:transaction-topic}")
    //@Value("transaction-topic")
    private String topic;
    
    @Value("${rocketmq.consumer.group:fraud-detection-consumer-group}")
    //@Value("fraud-detaction-consumer-group")
    private String consumerGroup;
    
    @Value("${rocketmq.producer.group:fraud-detection-producer-group}")
    private String producerGroup;

    @Value("${rocketmq.access-key:}")
    private String accessKey;
    
    @Value("${rocketmq.secret-key:}")
    private String secretKey;

    private Producer producer;
    private PushConsumer consumer;
    private Consumer<String> transactionMessageHandler;
    private ClientServiceProvider provider;

    @PostConstruct
    public void init() {
        try {
            logger.info("Initializing RocketMQ with nameServer: {}", nameServer);
            provider = ClientServiceProvider.loadService();
            // System.out.println("name-server: " + nameServer);
            // System.out.println("access-key: " + accessKey);
            // System.out.println("secret-key: " + secretKey);
            // System.out.println("topic: " + topic);
            // System.out.println("consumerGroup: " + consumerGroup);
            // System.out.println("producerGroup: " + producerGroup);

            ClientConfiguration configuration;
            if (accessKey != null && !accessKey.isEmpty() && secretKey != null && !secretKey.isEmpty()) {
                configuration = ClientConfiguration.newBuilder()
                    .setEndpoints(nameServer)
                    .setNamespace(instanceId) // 设置serverless MQ实例ID
                    .setCredentialProvider(new org.apache.rocketmq.client.apis.StaticSessionCredentialsProvider(accessKey, secretKey))
                    .build();
                logger.info("Using AccessKey authentication for RocketMQ: {}", nameServer);
            } else {
                configuration = ClientConfiguration.newBuilder()
                    .setEndpoints(nameServer)
                    .build();
                logger.info("Using RocketMQ without authentication: {}", nameServer);
            }
            
            // 初始化生产者
            producer = provider.newProducerBuilder()
                .setClientConfiguration(configuration)
                .setTopics(topic)
                .build();
            
            // 初始化消费者
            FilterExpression filterExpression = new FilterExpression("*", FilterExpressionType.TAG);
            consumer = provider.newPushConsumerBuilder()
                .setClientConfiguration(configuration)
                .setConsumerGroup(consumerGroup)
                .setSubscriptionExpressions(Collections.singletonMap(topic, filterExpression))
                .setMessageListener(new MessageListener() {
                    @Override
                    public ConsumeResult consume(org.apache.rocketmq.client.apis.message.MessageView messageView) {
                        try {
                            String message = StandardCharsets.UTF_8.decode(messageView.getBody()).toString();
                            logger.info("Received message from RocketMQ: {}", message);
                            
                            // 处理交易消息
                            if (transactionMessageHandler != null) {
                                transactionMessageHandler.accept(message);
                            }
                            
                            return ConsumeResult.SUCCESS;
                        } catch (Exception e) {
                            logger.error("Failed to process message", e);
                            return ConsumeResult.FAILURE;
                        }
                    }
                })
                .build();
            logger.info("RocketMQ initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize RocketMQ", e);
            throw new RuntimeException("RocketMQ initialization failed", e);
        }
    }

    /**
     * 发送消息到消息队列
     * @param messageBody 消息内容
     * @param messageKey 消息键
     * @return 是否发送成功
     */
    public boolean sendMessage(String messageBody, String messageKey) {
        if (producer == null) {
            logger.warn("Producer not initialized, cannot send message: {}", messageKey);
            return false;
        }
        try {
            Message message = provider.newMessageBuilder()
                .setTopic(topic)
                .setKeys(messageKey)
                .setBody(messageBody.getBytes(StandardCharsets.UTF_8))
                .build();
            producer.send(message);
            logger.info("Message sent successfully: {}", messageKey);
            return true;
        } catch (Exception e) {
            logger.error("Failed to send message: {}", messageKey, e);
            return false;
        }
    }

    /**
     * 设置交易消息处理器
     * @param handler 消息处理器
     */
    public void setTransactionMessageHandler(Consumer<String> handler) {
        this.transactionMessageHandler = handler;
        logger.info("Transaction message handler set");
    }

    @PreDestroy
    public void destroy() {
        if (producer != null) {
            try {
                producer.close();
            } catch (RuntimeException e) {
                logger.error("Failed to close RocketMQ producer", e);
            }
            catch (Exception e) {
                logger.error("Failed to close RocketMQ producer", e);
            }
        }
        if (consumer != null) {
            try {
                consumer.close();
            } catch (RuntimeException e) {
                logger.error("Failed to close RocketMQ consumer", e);
            }
            catch (Exception e) {
                logger.error("Failed to close RocketMQ consumer", e);
            }
        }
    }
}