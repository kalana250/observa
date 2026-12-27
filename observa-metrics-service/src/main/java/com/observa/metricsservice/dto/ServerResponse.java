package com.observa.metricsservice.dto;

import com.observa.metricsservice.model.ServerStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServerResponse {
    private UUID id;
    private String name;
    private String hostname;
    private String ipAddress;
    private String operatingSystem;
    private String osVersion;
    private String location;
    private String environment;
    private String tags;
    private ServerStatus status;
    private Integer cpuCores;
    private Double totalMemoryGb;
    private Double totalDiskGb;
    private LocalDateTime lastSeenAt;
    private LocalDateTime createdAt;

    // Current metrics
    private Double currentCpuUsage;
    private Double currentMemoryUsage;
    private Double currentDiskUsage;
}