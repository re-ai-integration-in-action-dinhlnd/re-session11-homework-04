package com.re.controller;

import com.re.service.PromptRegistryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/prompt")
public class PromptController {

    private static final Logger log = LoggerFactory.getLogger(PromptController.class);
    private final PromptRegistryService promptRegistryService;

    public PromptController(PromptRegistryService promptRegistryService) {
        this.promptRegistryService = promptRegistryService;
    }

    @GetMapping("/test")
    public String testPrompt() {
        Map<String, Object> variables = Map.of(
                "current_balance", "1,500,000 VND",
                "user_name", "Nguyen Van A",
                "bank_policy", "Chuyển khoản tối đa 50tr/ngày"
        );

        long start = System.currentTimeMillis();
        String prompt = promptRegistryService.getPrompt("banking_transfer_prompt", variables);
        long end = System.currentTimeMillis();

        log.info("Prompt retrieved in {} ms", (end - start));
        return prompt;
    }
}
