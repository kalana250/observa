package com.observa.cicdservice.model;

public enum PipelineStatus {
    QUEUED,
    RUNNING,
    SUCCESS,
    FAILED,
    CANCELLED,
    TIMEOUT,
    SKIPPED
}