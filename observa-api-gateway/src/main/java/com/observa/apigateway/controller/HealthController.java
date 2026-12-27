package com.observa.apigateway.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "Observa API Gateway",
                "timestamp", LocalDateTime.now(),
                "version", "1.0.0"
        );
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "name", "Observa API Gateway",
                "description",
                "Central entry point for all services",
                "routes", Map.of(
                        "auth", "/api/auth/**",
                        "metrics", "/api/metrics/**",
                        "alerts", "/api/alerts/**",
                        "logs", "/api/logs/**",
                        "containers", "/api/containers/**",
                        "ml", "/api/ml/**"
                ),
                "features", Map.of(
                        "jwt-validation", true,
                        "circuit-breaker", true,
                        "fallback", true,
                        "cors", true,
                        "rate-limiting", false
                )
        );
    }
}