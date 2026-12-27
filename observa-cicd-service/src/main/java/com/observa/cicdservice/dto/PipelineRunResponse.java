package com.observa.cicdservice.dto;

import com.observa.cicdservice.model.PipelineStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PipelineRunResponse {
    private UUID id;
    private UUID pipelineId;
    private String pipelineName;
    private Integer runNumber;
    private PipelineStatus status;
    private String commitSha;
    private String commitMessage;
    private String commitAuthor;
    private String branch;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long durationSeconds;
    private String logsUrl;
    private String errorMessage;
}