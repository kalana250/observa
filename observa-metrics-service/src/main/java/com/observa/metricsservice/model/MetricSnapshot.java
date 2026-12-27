package com.observa.metricsservice.model;

import java.time.Instant;
import java.util.UUID;

// Java 21 Record — clean DTO
public record MetricSnapshot(
        UUID serverId,
        String serverName,
        double cpuUsage,
        double memoryUsage,
        double diskUsage,
        long networkIn,
        long networkOut,
        double loadAverage,
        int processCount,
        Instant timestamp
) {
    // Compact constructor for validation
    public MetricSnapshot {
        if (cpuUsage < 0 || cpuUsage > 100) {
            throw new IllegalArgumentException(
                    "CPU usage must be between 0 and 100");
        }
        if (memoryUsage < 0 || memoryUsage > 100) {
            throw new IllegalArgumentException(
                    "Memory usage must be between 0 and 100");
        }
    }
}