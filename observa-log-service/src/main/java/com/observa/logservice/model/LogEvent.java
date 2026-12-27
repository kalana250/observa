package com.observa.logservice.model;

import java.time.Instant;
import java.util.Map;

public record LogEvent(
        String serviceName,
        String organizationId,
        LogLevel level,
        String message,
        String thread,
        String className,
        String methodName,
        String exception,
        String stackTrace,
        Map<String, Object> metadata,
        String hostname,
        String requestId,
        Instant timestamp
) {}