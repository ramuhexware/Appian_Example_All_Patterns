package com.appian.patterns.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class LoanJmsConsumer {

    private static final Logger log = LoggerFactory.getLogger(LoanJmsConsumer.class);

   
    @JmsListener(destination = "loan-processing-queue")
    public void processLoanApplication(String message) {
        log.info("[JMS Consumer] Received loan application event from Appian: {}", message);
        try {
            handleApplicationPayload(message);
        } catch (Exception e) {
            log.error("[JMS Consumer] Failed to process loan application event: {}", e.getMessage(), e);
        }
    }

   
    @JmsListener(destination = "loan-notification-queue")
    public void handleLoanNotification(String message) {
        log.info("[JMS Consumer] Received loan status notification from Appian: {}", message);
        log.info("[JMS Consumer] Notification payload: {}", message);
    }

    private void handleApplicationPayload(String jsonPayload) {
        // Parse and process loan application data received from Appian workflow.
        // In a real implementation this would deserialise the JSON and trigger
        // downstream processing (credit check, document validation, etc.).
        log.info("[JMS Consumer] Processing application payload: {}", jsonPayload);
    }
}
