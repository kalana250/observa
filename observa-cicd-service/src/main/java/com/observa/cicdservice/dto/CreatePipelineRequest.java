package com.observa.cicdservice.dto;

import com.observa.cicdservice.model.PipelineProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePipelineRequest {

    @NotBlank(message = "Pipeline name is required")
    private String name;

    @NotBlank(message = "Repository URL is required")
    private String repository;

    private String branch;

    @NotNull(message = "Provider is required")
    private PipelineProvider provider;

    @NotNull(message = "Organization ID is required")
    private UUID organizationId;
}