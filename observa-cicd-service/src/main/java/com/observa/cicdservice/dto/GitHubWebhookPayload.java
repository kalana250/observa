package com.observa.cicdservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GitHubWebhookPayload {

    private String action;

    @JsonProperty("workflow_run")
    private Map<String, Object> workflowRun;

    private Map<String, Object> repository;

    private Map<String, Object> sender;

    @JsonProperty("head_commit")
    private Map<String, Object> headCommit;
}