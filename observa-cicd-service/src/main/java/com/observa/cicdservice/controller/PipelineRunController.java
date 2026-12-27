package com.observa.cicdservice.controller;

import com.observa.cicdservice.dto.ApiResponse;
import com.observa.cicdservice.dto.PipelineRunResponse;
import com.observa.cicdservice.service.PipelineRunService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cicd/runs")
@RequiredArgsConstructor
public class PipelineRunController {

    private final PipelineRunService pipelineRunService;

    @GetMapping("/pipeline/{pipelineId}")
    public ResponseEntity<ApiResponse<Page<PipelineRunResponse>>>
    getRunsByPipeline(
            @PathVariable UUID pipelineId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<PipelineRunResponse> runs =
                pipelineRunService.getRunsByPipeline(
                        pipelineId, page, size);
        return ResponseEntity.ok(
                ApiResponse.success(runs, "Runs retrieved"));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<PipelineRunResponse>>>
    getRecentRuns(@RequestParam UUID organizationId) {
        List<PipelineRunResponse> runs =
                pipelineRunService.getRecentRuns(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(runs, "Recent runs"));
    }
}