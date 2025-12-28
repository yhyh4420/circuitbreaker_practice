package com.example.demo.scheduler;

import com.example.demo.service.ExternalApiService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiCallScheduler {

    private final ExternalApiService externalApiService;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @Scheduled(fixedRate = 1000)
    public void callExternalApi() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("primaryApi");
        CircuitBreaker.State state = circuitBreaker.getState();

        log.info("Circuit State: {} Breaker Metrics - Failure Rate: {}%, Success Rate: {}%",
                state,
                circuitBreaker.getMetrics().getFailureRate(),
                100-circuitBreaker.getMetrics().getFailureRate());

        try {
            String result = externalApiService.callPrimaryServer();
        } catch (Exception ignored) {
        }

    }
}