package com.observa.cicdservice.controller;

import com.observa.cicdservice.dto.ApiResponse;
import com.observa.cicdservice.dto.GitHubWebhookPayload;
import com.observa.cicdservice.model.PipelineRun;
import com.observa.cicdservice.service.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cicd/webhooks")
@RequiredArgsConstructor
@Slf4j
public class WebhookController {

    private final WebhookService webhookService;

    @PostMapping("/github")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
    handleGitHubWebhook(
            @RequestHeader(value = "X-GitHub-Event",
                    required = false) String eventType,
            @RequestHeader(value = "X-Hub-Signature-256",
                    required = false) String signature,
            @RequestBody GitHubWebhookPayload payload) {

        log.info("Received GitHub webhook: event={}", eventType);

        try {
            PipelineRun run =
                    webhookService.processGitHubWebhook(payload);

            Map<String, Object> response = Map.of(
                    "received", true,
                    "eventType", eventType != null ? eventType : "unknown",
                    "runId", run != null ? run.getId().toString() : "none"
            );

            return ResponseEntity.ok(
                    ApiResponse.success(response,
                            "Webhook processed successfully"));

        } catch (Exception e) {
            log.error("Webhook processing failed: {}",
                    e.getMessage());
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(
                            "Failed to process webhook: " + e.getMessage()));
        }
    }

    @PostMapping("/jenkins")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
    handleJenkinsWebhook(
            @RequestBody Map<String, Object> payload) {

        log.info("Received Jenkins webhook");

        try {
            PipelineRun run =
                    webhookService.processJenkinsWebhook(payload);

            Map<String, Object> response = Map.of(
                    "received", true,
                    "runId", run != null ? run.getId().toString() : "none"
            );

            return ResponseEntity.ok(
                    ApiResponse.success(response,
                            "Jenkins webhook processed"));

        } catch (Exception e) {
            log.error("Jenkins webhook failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    ApiResponse.error(
                            "Failed to process: " + e.getMessage()));
        }
    }

    @PostMapping("/test")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
    testWebhook(@RequestBody Map<String, Object> payload) {

        log.info("Test webhook received: {}", payload);

        return ResponseEntity.ok(
                ApiResponse.success(
                        Map.of("echo", payload),
                        "Test webhook received successfully"));
    }
}