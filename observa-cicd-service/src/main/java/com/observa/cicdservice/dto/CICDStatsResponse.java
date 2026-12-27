package com.observa.cicdservice.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CICDStatsResponse {
    private long totalPipelines;
    private long activePipelines;
    private long totalRuns;
    private long successfulRuns;
    private long failedRuns;
    private double overallSuccessRate;
    private double averageDurationSeconds;
    private long deploymentsToday;
    private Map<String, Long> runsByProvider;
}