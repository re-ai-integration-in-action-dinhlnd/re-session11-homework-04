package com.re.controller;

import com.re.service.TestService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    private final TestService testService;

    public TestController(TestService testService) {
        this.testService = testService;
    }

    @GetMapping("/api/test-tracing")
    public String testTracing() {
        log.info("Received request in Controller layer.");
        String result = testService.processTransaction();
        log.info("Completed request in Controller layer with result: {}", result);
        return result;
    }
}
