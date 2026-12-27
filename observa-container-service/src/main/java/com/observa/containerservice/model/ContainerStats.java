package com.observa.containerservice.model;

import java.time.Instant;

public record ContainerStats(
        String containerId,
        String containerName,
        double cpuUsagePercent,
        long memoryUsageBytes,
        long memoryLimitBytes,
        double memoryUsagePercent,
        long networkRxBytes,
        long networkTxBytes,
        long blockReadBytes,
        long blockWriteBytes,
        int pids,
        Instant timestamp
) {}