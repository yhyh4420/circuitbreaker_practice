package com.example.demo.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalApiService {

    private final RestTemplate restTemplate;

    @Value("${external.primary-server.url}")
    private String primaryServerUrl;

    @Value("${external.fallback-server.url}")
    private String fallbackServerUrl;

    @CircuitBreaker(name = "primaryApi", fallbackMethod = "fallbackCall")
    @Retry(name = "primaryApi")
    public String callPrimaryServer() {
        log.info("Calling PRIMARY server: {}", primaryServerUrl);

        ResponseEntity<String> response = restTemplate.getForEntity(
                primaryServerUrl + "/api/data", String.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Primary server returned error: " + response.getStatusCode());
        }

        log.info("PRIMARY server response: {}", response.getBody());
        return response.getBody();
    }

    public String fallbackCall(Throwable throwable) {
        log.warn("Circuit breaker OPEN - Falling back to backup server. Reason: {}", throwable.getMessage());

        try {
            ResponseEntity<String> response = restTemplate.getForEntity(
                    fallbackServerUrl + "/api/data", String.class);
            log.info("FALLBACK server response: {}", response.getBody());
            return response.getBody();
        } catch (Exception e) {
            log.error("Fallback server also failed: {}", e.getMessage());
            return "All servers unavailable - Service degraded";
        }
    }
}