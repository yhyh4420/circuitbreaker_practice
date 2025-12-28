package com.example.fallback;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class FallbackController {

    @GetMapping("/api/data")
    public String getData() {
        log.info("Fallback server responding - always OK");
        return "Response from FALLBACK Server - OK (Backup)";
    }

    @GetMapping("/health")
    public String health() {
        return "Fallback Server is UP";
    }
}