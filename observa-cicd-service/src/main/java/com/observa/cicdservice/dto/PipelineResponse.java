package com.observa.cicdservice.dto;

import com.observa.cicdservice.model.PipelineProvider;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PipelineResponse {
    private UUID id;
    private String name;
    private String repository;
    private String branch;
    private PipelineProvider provider;
    private boolean active;
    private Integer totalRuns;
    private Integer successfulRuns;
    private Integer failedRuns;
    private Double successRate;
    private LocalDateTime lastRunAt;
    private LocalDateTime createdAt;
}