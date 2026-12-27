package com.observa.containerservice.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContainerStatsResponse {
    private long totalContainers;
    private long runningContainers;
    private long stoppedContainers;
    private long restartingContainers;
    private long unhealthyContainers;
    private Map<String, Long> containersByImage;
}