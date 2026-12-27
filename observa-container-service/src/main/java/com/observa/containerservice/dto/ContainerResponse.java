package com.observa.containerservice.dto;

import com.observa.containerservice.model.ContainerStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContainerResponse {
    private UUID id;
    private String containerId;
    private String name;
    private String image;
    private String imageTag;
    private ContainerStatus status;
    private String state;
    private String ports;
    private String command;
    private String hostServer;
    private Integer restartCount;
    private boolean autoRestartEnabled;
    private LocalDateTime lastSeenAt;
    private LocalDateTime startedAt;
    private LocalDateTime createdAt;

    // Current stats
    private Double currentCpuUsage;
    private Double currentMemoryUsage;
    private Long memoryLimitMb;
}