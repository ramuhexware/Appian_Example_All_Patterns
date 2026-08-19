package com.appian.patterns.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class LoanKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(LoanKafkaConsumer.class);

   
    @KafkaListener(topics = "loan-events-topic", groupId = "loan-processing-group")
    public void consumeLoanEvent(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.info("[Kafka Consumer] Received loan event from Appian on topic '{}': {}", topic, message);
        try {
            handleLoanEvent(message);
        } catch (Exception e) {
            log.error("[Kafka Consumer] Failed to handle loan event: {}", e.getMessage(), e);
        }
    }

  
    @KafkaListener(topics = "loan-approval-topic", groupId = "loan-approval-group")
    public void consumeLoanApprovalEvent(@Payload String message) {
        log.info("[Kafka Consumer] Received loan approval event from Appian: {}", message);
        log.info("[Kafka Consumer] Processing approval decision for payload: {}", message);
    }

    private void handleLoanEvent(String jsonPayload) {
        // Deserialise the loan event JSON and trigger downstream processing.
        // In a real implementation: credit risk engine, document generation, etc.
        log.info("[Kafka Consumer] Processing loan event payload: {}", jsonPayload);
    }
}
