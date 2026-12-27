package com.observa.logservice.dto;

import com.observa.logservice.model.LogLevel;
import lombok.*;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogResponse {
    private String id;
    private String serviceName;
    private LogLevel level;
    private String message;
    private String thread;
    private String className;
    private String methodName;
    private String exception;
    private String stackTrace;
    private Map<String, Object> metadata;
    private Instant timestamp;
    private String hostname;
    private String requestId;
}