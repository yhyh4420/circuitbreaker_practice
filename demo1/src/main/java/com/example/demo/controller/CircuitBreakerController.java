package com.example.demo.controller;

import com.example.demo.service.ExternalApiService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/circuit-breaker")
@RequiredArgsConstructor
public class CircuitBreakerController {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final ExternalApiService externalApiService;

    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("primaryApi");
        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();

        Map<String, Object> status = new HashMap<>();
        status.put("state", circuitBreaker.getState().name());
        status.put("failureRate", metrics.getFailureRate());
        status.put("numberOfBufferedCalls", metrics.getNumberOfBufferedCalls());
        status.put("numberOfFailedCalls", metrics.getNumberOfFailedCalls());
        status.put("numberOfSuccessfulCalls", metrics.getNumberOfSuccessfulCalls());
        status.put("numberOfSlowCalls", metrics.getNumberOfSlowCalls());
        status.put("numberOfNotPermittedCalls", metrics.getNumberOfNotPermittedCalls());

        return status;
    }

    @GetMapping("/call")
    public String manualCall() {
        return externalApiService.callPrimaryServer();
    }
}
