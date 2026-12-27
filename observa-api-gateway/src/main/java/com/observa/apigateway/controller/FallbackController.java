package com.observa.apigateway.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    // Explicit logger instead of Lombok @Slf4j
    private static final Logger log = LoggerFactory.getLogger(FallbackController.class);

    @RequestMapping(value = "/auth",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Map<String, Object>> authFallback() {
        log.warn("Auth Service fallback triggered");
        return buildFallbackResponse(
                "Authentication Service",
                "auth-service");
    }

    @RequestMapping(value = "/metrics",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Map<String, Object>> metricsFallback() {
        log.warn("Metrics Service fallback triggered");
        return buildFallbackResponse(
                "Metrics Service",
                "metrics-service");
    }

    @RequestMapping(value = "/alert",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Map<String, Object>> alertFallback() {
        log.warn("Alert Service fallback triggered");
        return buildFallbackResponse(
                "Alert Service",
                "alert-service");
    }

    @RequestMapping(value = "/log",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Map<String, Object>> logFallback() {
        log.warn("Log Service fallback triggered");
        return buildFallbackResponse(
                "Log Service",
                "log-service");
    }

    @RequestMapping(value = "/container",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Map<String, Object>> containerFallback() {
        log.warn("Container Service fallback triggered");
        return buildFallbackResponse(
                "Container Service",
                "container-service");
    }

    @RequestMapping(value = "/ml",
            method = {RequestMethod.GET, RequestMethod.POST,
                    RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<Map<String, Object>> mlFallback() {
        log.warn("ML Service fallback triggered");
        return buildFallbackResponse(
                "ML Service",
                "ml-service");
    }

    private ResponseEntity<Map<String, Object>>
    buildFallbackResponse(
            String serviceName,
            String serviceId) {

        Map<String, Object> response = Map.of(
                "success", false,
                "message", serviceName +
                        " is temporarily unavailable. " +
                        "Please try again in a few moments.",
                "service", serviceId,
                "status", "SERVICE_UNAVAILABLE",
                "timestamp", LocalDateTime.now().toString(),
                "suggestion", "The service may be down or " +
                        "experiencing issues. Our team has been notified."
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }
}