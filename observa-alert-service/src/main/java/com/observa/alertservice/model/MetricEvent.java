package com.observa.alertservice.model;

import java.time.Instant;
import java.util.UUID;

public record MetricEvent(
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
) {}