package com.observa.logservice.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document(collection = "logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogEntry {

    @Id
    private String id;

    @Indexed
    private String serviceName;

    @Indexed
    private String organizationId;

    @Indexed
    private LogLevel level;

    private String message;

    private String thread;

    private String className;

    private String methodName;

    private String exception;

    private String stackTrace;

    private Map<String, Object> metadata;

    @Indexed
    private Instant timestamp;

    private String hostname;

    private String requestId;
}