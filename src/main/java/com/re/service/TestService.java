package com.re.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TestService {
    private static final Logger log = LoggerFactory.getLogger(TestService.class);

    public String processTransaction() {
        log.info("Processing transaction in Service layer...");
        // Simulate some business logic
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log.info("Transaction processed successfully.");
        return "SUCCESS";
    }
}
