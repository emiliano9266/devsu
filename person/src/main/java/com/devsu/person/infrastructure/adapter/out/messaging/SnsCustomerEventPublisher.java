package com.devsu.person.infrastructure.adapter.out.messaging;

import com.devsu.person.application.port.out.CustomerEventPublisherPort;
import com.devsu.person.domain.event.CustomerEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.MessageAttributeValue;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SnsCustomerEventPublisher implements CustomerEventPublisherPort {

    private final SnsClient snsClient;
    private final ObjectMapper objectMapper;
    private final MessagingProperties properties;
    private volatile String topicArn;

    @Override
    public void publish(CustomerEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(event);
                }
            });
        } else {
            send(event);
        }
    }

    private void send(CustomerEvent event) {
        try {
            PublishRequest request = PublishRequest.builder()
                    .topicArn(resolveTopicArn())
                    .message(objectMapper.writeValueAsString(event))
                    .messageAttributes(Map.of("eventType", MessageAttributeValue.builder()
                            .dataType("String").stringValue(event.type().name()).build()))
                    .build();
            String messageId = snsClient.publish(request).messageId();
            log.info("Event {} published for customer {} (messageId={})", event.type(), event.customerId(), messageId);
        } catch (SdkException | JsonProcessingException ex) {
            log.error("Could not publish event {} for customer {}", event.type(), event.customerId(), ex);
        }
    }

    private String resolveTopicArn() {
        if (topicArn == null) {
            topicArn = snsClient.createTopic(b -> b.name(properties.topicName())).topicArn();
        }
        return topicArn;
    }
}
