package com.observa.apigateway.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Explicit logger instead of Lombok @Slf4j
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>>
    handleServiceUnavailable(
            ResourceAccessException ex) {

        log.error("Service unavailable: {}", ex.getMessage());

        Map<String, Object> response = Map.of(
                "success", false,
                "message", "The requested service is " +
                        "currently unavailable. Please try again later.",
                "status", "SERVICE_UNAVAILABLE",
                "timestamp", LocalDateTime.now().toString()
        );

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>>
    handleGenericException(Exception ex) {

        log.error("Gateway error: {}", ex.getMessage());

        Map<String, Object> response = Map.of(
                "success", false,
                "message", "An error occurred while " +
                        "processing your request.",
                "error", ex.getClass().getSimpleName(),
                "details", ex.getMessage() != null ?
                        ex.getMessage() : "Unknown error",
                "timestamp", LocalDateTime.now().toString()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }
}