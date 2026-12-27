package com.observa.cicdservice.model;

public enum PipelineProvider {
    GITHUB_ACTIONS,
    JENKINS,
    GITLAB_CI,
    CIRCLE_CI,
    BITBUCKET_PIPELINES,
    AZURE_DEVOPS
}