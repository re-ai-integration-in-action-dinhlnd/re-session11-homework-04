package com.re.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
@EnableCaching
public class LangfuseConfig {

    @Value("${langfuse.host:http://localhost:3000}")
    private String host;

    @Value("${langfuse.public-key:pk-lf-1234567890}")
    private String publicKey;

    @Value("${langfuse.secret-key:sk-lf-1234567890}")
    private String secretKey;

    @Bean
    public RestClient langfuseClient() {
        String authStr = publicKey + ":" + secretKey;
        String encodedAuth = Base64.getEncoder().encodeToString(authStr.getBytes(StandardCharsets.UTF_8));

        return RestClient.builder()
                .baseUrl(host)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + encodedAuth)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }
}
