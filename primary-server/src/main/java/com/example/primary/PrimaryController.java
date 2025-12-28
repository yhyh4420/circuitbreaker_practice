package com.example.primary;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Random;

@Slf4j
@RestController
@RequiredArgsConstructor
public class PrimaryController {

    private final StringRedisTemplate redisTemplate;
    private final Random random = new Random();

    @GetMapping("/api/data")
    public ResponseEntity<String> getData() {
        int failureRate = getFailureRate();
        log.info("Current failure rate: {}%", failureRate);

        if (random.nextInt(100) < failureRate) {
            log.warn("Simulating failure (failure rate: {}%)", failureRate);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Primary Server Error - Simulated Failure");
        }

        log.info("Returning success response");
        return ResponseEntity.ok("Response from PRIMARY Server - OK");
    }

    private int getFailureRate() {
        try {
            String value = redisTemplate.opsForValue().get("failure_rate");
            if (value != null) {
                int rate = Integer.parseInt(value);
                return Math.max(0, Math.min(100, rate));
            }
        } catch (Exception e) {
            log.error("Failed to get failure_rate from Redis: {}", e.getMessage());
        }
        return 0; // default 0%
    }

    @GetMapping("/health")
    public String health() {
        return "Primary Server is UP";
    }
}