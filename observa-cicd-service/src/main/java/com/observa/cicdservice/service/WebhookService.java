package com.observa.cicdservice.service;

import com.observa.cicdservice.dto.GitHubWebhookPayload;
import com.observa.cicdservice.model.Pipeline;
import com.observa.cicdservice.model.PipelineProvider;
import com.observa.cicdservice.model.PipelineRun;
import com.observa.cicdservice.model.PipelineStatus;
import com.observa.cicdservice.repository.PipelineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final PipelineRepository pipelineRepository;
    private final PipelineRunService pipelineRunService;

    @Transactional
    public PipelineRun processGitHubWebhook(
            GitHubWebhookPayload payload) {
        log.info("Processing GitHub webhook: action={}",
                payload.getAction());

        try {
            // Extract repository info
            String repoFullName = (String) payload.getRepository()
                    .get("full_name");
            String repoUrl = (String) payload.getRepository()
                    .get("html_url");

            // Find or auto-create pipeline
            Pipeline pipeline = findOrCreatePipeline(
                    repoFullName, repoUrl);

            // Extract workflow run info
            Map<String, Object> workflowRun = payload.getWorkflowRun();
            if (workflowRun == null) {
                log.warn("No workflow_run in payload");
                return null;
            }

            String runId = String.valueOf(workflowRun.get("id"));
            String headSha = (String) workflowRun.get("head_sha");
            String headBranch = (String) workflowRun.get("head_branch");
            String conclusion = (String) workflowRun.get("conclusion");
            String status = (String) workflowRun.get("status");

            // Get commit info
            String commitMessage = "";
            String commitAuthor = "";
            if (payload.getHeadCommit() != null) {
                commitMessage = String.valueOf(
                        payload.getHeadCommit().get("message"));
                Map<String, Object> author =
                        (Map<String, Object>) payload.getHeadCommit()
                                .get("author");
                if (author != null) {
                    commitAuthor = String.valueOf(
                            author.get("name"));
                }
            }

            // Map GitHub status to our status
            PipelineStatus pipelineStatus = mapGitHubStatus(
                    status, conclusion);

            // Create or update run
            PipelineRun run = pipelineRunService.createRun(
                    pipeline,
                    runId,
                    headSha,
                    commitMessage,
                    commitAuthor,
                    headBranch,
                    pipelineStatus
            );

            // Update if completed
            if (conclusion != null) {
                pipelineRunService.updateRunStatus(
                        runId, pipelineStatus);
            }

            log.info("GitHub webhook processed: run={}, status={}",
                    runId, pipelineStatus);

            return run;

        } catch (Exception e) {
            log.error("Error processing GitHub webhook: {}",
                    e.getMessage(), e);
            throw new RuntimeException(
                    "Webhook processing failed: " + e.getMessage());
        }
    }

    @Transactional
    public PipelineRun processJenkinsWebhook(
            Map<String, Object> payload) {
        log.info("Processing Jenkins webhook");

        try {
            String jobName = (String) payload.get("name");
            String buildUrl = (String) payload.get("url");

            Map<String, Object> build =
                    (Map<String, Object>) payload.get("build");

            if (build == null) {
                throw new RuntimeException(
                        "No build info in payload");
            }

            String buildNumber = String.valueOf(
                    build.get("number"));
            String phase = (String) build.get("phase");
            String status = (String) build.get("status");

            // Find or create pipeline
            Pipeline pipeline = findOrCreatePipeline(
                    jobName, buildUrl);

            // Map Jenkins phase to status
            PipelineStatus pipelineStatus = mapJenkinsStatus(
                    phase, status);

            // Create run
            PipelineRun run = pipelineRunService.createRun(
                    pipeline,
                    buildNumber,
                    "N/A",
                    "Jenkins build #" + buildNumber,
                    "Jenkins",
                    "main",
                    pipelineStatus
            );

            // Update if completed
            if ("COMPLETED".equals(phase) ||
                    "FINALIZED".equals(phase)) {
                pipelineRunService.updateRunStatus(
                        buildNumber, pipelineStatus);
            }

            return run;

        } catch (Exception e) {
            log.error("Error processing Jenkins webhook: {}",
                    e.getMessage(), e);
            throw new RuntimeException(
                    "Webhook processing failed: " + e.getMessage());
        }
    }

    private Pipeline findOrCreatePipeline(
            String repoName, String repoUrl) {
        Optional<Pipeline> existing = pipelineRepository
                .findByRepository(repoUrl);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Auto-create pipeline if not found
        Pipeline newPipeline = Pipeline.builder()
                .name(repoName)
                .repository(repoUrl)
                .branch("main")
                .provider(PipelineProvider.GITHUB_ACTIONS)
                .organizationId(UUID.fromString(
                        "00000000-0000-0000-0000-000000000001"))
                .active(true)
                .totalRuns(0)
                .successfulRuns(0)
                .failedRuns(0)
                .build();

        return pipelineRepository.save(newPipeline);
    }

    private PipelineStatus mapGitHubStatus(
            String status, String conclusion) {
        if ("in_progress".equals(status) ||
                "queued".equals(status)) {
            return PipelineStatus.RUNNING;
        }

        if (conclusion == null) {
            return PipelineStatus.RUNNING;
        }

        return switch (conclusion) {
            case "success" -> PipelineStatus.SUCCESS;
            case "failure" -> PipelineStatus.FAILED;
            case "cancelled" -> PipelineStatus.CANCELLED;
            case "skipped" -> PipelineStatus.SKIPPED;
            case "timed_out" -> PipelineStatus.TIMEOUT;
            default -> PipelineStatus.QUEUED;
        };
    }

    private PipelineStatus mapJenkinsStatus(
            String phase, String status) {
        if ("STARTED".equals(phase)) {
            return PipelineStatus.RUNNING;
        }

        if (status == null) {
            return PipelineStatus.RUNNING;
        }

        return switch (status.toUpperCase()) {
            case "SUCCESS" -> PipelineStatus.SUCCESS;
            case "FAILURE", "FAILED" -> PipelineStatus.FAILED;
            case "ABORTED" -> PipelineStatus.CANCELLED;
            case "UNSTABLE" -> PipelineStatus.FAILED;
            default -> PipelineStatus.RUNNING;
        };
    }
}