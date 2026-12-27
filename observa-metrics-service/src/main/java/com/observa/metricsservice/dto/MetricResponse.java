package com.observa.metricsservice.dto;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetricResponse {
    private UUID serverId;
    private String serverName;
    private Double cpuUsage;
    private Double memoryUsage;
    private Double diskUsage;
    private Long networkIn;
    private Long networkOut;
    private Double loadAverage;
    private Integer processCount;
    private Instant timestamp;
}