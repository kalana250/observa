package com.observa.cicdservice.controller;

import com.observa.cicdservice.dto.ApiResponse;
import com.observa.cicdservice.dto.CreatePipelineRequest;
import com.observa.cicdservice.dto.PipelineResponse;
import com.observa.cicdservice.service.PipelineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cicd/pipelines")
@RequiredArgsConstructor
public class PipelineController {

    private final PipelineService pipelineService;

    @PostMapping
    public ResponseEntity<ApiResponse<PipelineResponse>>
    createPipeline(
            @Valid @RequestBody CreatePipelineRequest request) {
        PipelineResponse pipeline =
                pipelineService.createPipeline(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(pipeline,
                        "Pipeline created"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<PipelineResponse>>>
    getAllPipelines(@RequestParam UUID organizationId) {
        List<PipelineResponse> pipelines =
                pipelineService.getAllPipelines(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(pipelines,
                        "Pipelines retrieved"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PipelineResponse>>
    getPipelineById(@PathVariable UUID id) {
        PipelineResponse pipeline =
                pipelineService.getPipelineById(id);
        return ResponseEntity.ok(
                ApiResponse.success(pipeline, "Pipeline details"));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<PipelineResponse>>
    togglePipeline(@PathVariable UUID id) {
        PipelineResponse pipeline =
                pipelineService.togglePipeline(id);
        return ResponseEntity.ok(
                ApiResponse.success(pipeline, "Pipeline toggled"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePipeline(
            @PathVariable UUID id) {
        pipelineService.deletePipeline(id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Pipeline deleted"));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("CI/CD Service is running!");
    }
}