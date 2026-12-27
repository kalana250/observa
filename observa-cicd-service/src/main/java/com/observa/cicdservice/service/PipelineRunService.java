package com.observa.cicdservice.service;

import com.observa.cicdservice.dto.PipelineRunResponse;
import com.observa.cicdservice.model.Pipeline;
import com.observa.cicdservice.model.PipelineRun;
import com.observa.cicdservice.model.PipelineStatus;
import com.observa.cicdservice.repository.PipelineRepository;
import com.observa.cicdservice.repository.PipelineRunRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PipelineRunService {

    private final PipelineRunRepository pipelineRunRepository;
    private final PipelineRepository pipelineRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public PipelineRun createRun(
            Pipeline pipeline,
            String externalRunId,
            String commitSha,
            String commitMessage,
            String commitAuthor,
            String branch,
            PipelineStatus status) {

        return pipelineRunRepository
                .findByExternalRunId(externalRunId)
                .orElseGet(() -> {
                    PipelineRun run = PipelineRun.builder()
                            .pipeline(pipeline)
                            .externalRunId(externalRunId)
                            .runNumber(getNextRunNumber(pipeline))
                            .status(status)
                            .commitSha(commitSha)
                            .commitMessage(commitMessage)
                            .commitAuthor(commitAuthor)
                            .branch(branch)
                            .startedAt(LocalDateTime.now())
                            .build();

                    PipelineRun saved =
                            pipelineRunRepository.save(run);
                    publishRunEvent(saved, "CREATED");
                    return saved;
                });
    }

    @Transactional
    public PipelineRun updateRunStatus(
            String externalRunId,
            PipelineStatus newStatus) {

        PipelineRun run = pipelineRunRepository
                .findByExternalRunId(externalRunId)
                .orElseThrow(() ->
                        new RuntimeException("Run not found"));

        run.setStatus(newStatus);

        if (isCompletedStatus(newStatus)) {
            run.setCompletedAt(LocalDateTime.now());

            if (run.getStartedAt() != null) {
                long duration = Duration.between(
                        run.getStartedAt(),
                        run.getCompletedAt()
                ).getSeconds();
                run.setDurationSeconds(duration);
            }

            updatePipelineStats(run.getPipeline(), newStatus);
        }

        PipelineRun saved = pipelineRunRepository.save(run);
        publishRunEvent(saved, "STATUS_UPDATED");
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<PipelineRunResponse> getRunsByPipeline(
            UUID pipelineId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return pipelineRunRepository
                .findByPipelineIdOrderByCreatedAtDesc(
                        pipelineId, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public List<PipelineRunResponse> getRecentRuns(
            UUID organizationId) {
        return pipelineRunRepository
                .findTop20ByOrganizationId(organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void updatePipelineStats(
            Pipeline pipeline, PipelineStatus status) {
        pipeline.setTotalRuns(
                (pipeline.getTotalRuns() != null
                        ? pipeline.getTotalRuns() : 0) + 1);

        if (status == PipelineStatus.SUCCESS) {
            pipeline.setSuccessfulRuns(
                    (pipeline.getSuccessfulRuns() != null
                            ? pipeline.getSuccessfulRuns() : 0) + 1);
        } else if (status == PipelineStatus.FAILED) {
            pipeline.setFailedRuns(
                    (pipeline.getFailedRuns() != null
                            ? pipeline.getFailedRuns() : 0) + 1);
        }

        pipeline.setLastRunAt(LocalDateTime.now());
        pipelineRepository.save(pipeline);
    }

    private int getNextRunNumber(Pipeline pipeline) {
        return (pipeline.getTotalRuns() != null
                ? pipeline.getTotalRuns() : 0) + 1;
    }

    private boolean isCompletedStatus(PipelineStatus status) {
        return status == PipelineStatus.SUCCESS ||
                status == PipelineStatus.FAILED ||
                status == PipelineStatus.CANCELLED ||
                status == PipelineStatus.TIMEOUT;
    }

    private void publishRunEvent(
            PipelineRun run, String eventType) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", eventType);
            event.put("runId", run.getId().toString());
            event.put("pipelineId",
                    run.getPipeline().getId().toString());
            event.put("status", run.getStatus().name());
            event.put("organizationId",
                    run.getPipeline()
                            .getOrganizationId().toString());
            event.put("timestamp",
                    LocalDateTime.now().toString());

            kafkaTemplate.send("observa-cicd-events",
                    run.getId().toString(), event);

            if (run.getStatus() == PipelineStatus.FAILED) {
                kafkaTemplate.send("observa-alerts", event);
            }
        } catch (Exception e) {
            log.error("Failed to publish event: {}",
                    e.getMessage());
        }
    }

    private PipelineRunResponse mapToResponse(PipelineRun run) {
        return PipelineRunResponse.builder()
                .id(run.getId())
                .pipelineId(run.getPipeline().getId())
                .pipelineName(run.getPipeline().getName())
                .runNumber(run.getRunNumber())
                .status(run.getStatus())
                .commitSha(run.getCommitSha())
                .commitMessage(run.getCommitMessage())
                .commitAuthor(run.getCommitAuthor())
                .branch(run.getBranch())
                .startedAt(run.getStartedAt())
                .completedAt(run.getCompletedAt())
                .durationSeconds(run.getDurationSeconds())
                .logsUrl(run.getLogsUrl())
                .errorMessage(run.getErrorMessage())
                .build();
    }
}