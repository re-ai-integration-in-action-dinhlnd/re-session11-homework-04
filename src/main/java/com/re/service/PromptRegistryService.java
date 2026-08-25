package com.re.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class PromptRegistryService {

    private static final Logger log = LoggerFactory.getLogger(PromptRegistryService.class);

    private final RestClient langfuseClient;

    private static final String DEFAULT_FALLBACK_PROMPT = "Bạn là trợ lý ảo ngân hàng RikkeiPay. Vui lòng hỗ trợ khách hàng thực hiện giao dịch một cách an toàn và bảo mật. Thông tin hiện tại: Số dư {{current_balance}}, Khách hàng: {{user_name}}, Chính sách: {{bank_policy}}.";

    public PromptRegistryService(RestClient langfuseClient) {
        this.langfuseClient = langfuseClient;
    }

    /**
     * Tầng 1 & Tầng 2: Remote Fetch & In-Memory Cache (Caffeine 60s)
     */
    @Cacheable(value = "prompts", key = "#promptName", sync = true)
    public String fetchPromptFromLangfuse(String promptName) {
        log.info("Fetching prompt '{}' from Langfuse remote server...", promptName);
        try {
            JsonNode response = langfuseClient.get()
                    .uri("/api/public/v2/prompts/{promptName}?label=production", promptName)
                    .retrieve()
                    .body(JsonNode.class);

            if (response != null && response.has("prompt")) {
                String promptText = response.get("prompt").asText();
                log.info("Successfully fetched prompt '{}' from remote Langfuse", promptName);
                return promptText;
            } else {
                log.warn("Prompt '{}' not found in response, using fallback.", promptName);
                return DEFAULT_FALLBACK_PROMPT;
            }
        } catch (Exception e) {
            // Tầng 3: Defensive Fallback
            log.error("Failed to fetch prompt '{}' from Langfuse (Offline or Timeout): {}. Using Fallback Prompt.", promptName, e.getMessage());
            return DEFAULT_FALLBACK_PROMPT;
        }
    }

    /**
     * Tầng 4: Compile Variables
     */
    public String getPrompt(String promptName, Map<String, Object> variables) {
        // Lấy prompt có áp dụng cache và fallback
        String rawPrompt = fetchPromptFromLangfuse(promptName);
        return compilePrompt(rawPrompt, variables);
    }

    private String compilePrompt(String template, Map<String, Object> variables) {
        if (variables == null || variables.isEmpty()) {
            return template;
        }

        String compiled = template;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            compiled = compiled.replace(placeholder, String.valueOf(entry.getValue()));
        }
        return compiled;
    }
}
