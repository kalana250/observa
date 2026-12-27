package com.observa.cicdservice.service;

import com.observa.cicdservice.dto.CreatePipelineRequest;
import com.observa.cicdservice.dto.PipelineResponse;
import com.observa.cicdservice.model.Pipeline;
import com.observa.cicdservice.repository.PipelineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PipelineService {

    private final PipelineRepository pipelineRepository;

    @Transactional
    public PipelineResponse createPipeline(
            CreatePipelineRequest request) {
        log.info("Creating pipeline: {}", request.getName());

        Pipeline pipeline = Pipeline.builder()
                .name(request.getName())
                .repository(request.getRepository())
                .branch(request.getBranch() != null
                        ? request.getBranch() : "main")
                .provider(request.getProvider())
                .organizationId(request.getOrganizationId())
                .active(true)
                .totalRuns(0)
                .successfulRuns(0)
                .failedRuns(0)
                .build();

        Pipeline saved = pipelineRepository.save(pipeline);
        return mapToResponse(saved);
    }

    public List<PipelineResponse> getAllPipelines(
            UUID organizationId) {
        return pipelineRepository
                .findByOrganizationIdOrderByCreatedAtDesc(
                        organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PipelineResponse getPipelineById(UUID id) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pipeline not found"));
        return mapToResponse(pipeline);
    }

    @Transactional
    public PipelineResponse togglePipeline(UUID id) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Pipeline not found"));
        pipeline.setActive(!pipeline.isActive());
        return mapToResponse(pipelineRepository.save(pipeline));
    }

    @Transactional
    public void deletePipeline(UUID id) {
        if (!pipelineRepository.existsById(id)) {
            throw new RuntimeException("Pipeline not found");
        }
        pipelineRepository.deleteById(id);
        log.info("Pipeline deleted: {}", id);
    }

    private PipelineResponse mapToResponse(Pipeline pipeline) {
        Double successRate = 0.0;
        if (pipeline.getTotalRuns() != null &&
                pipeline.getTotalRuns() > 0) {
            successRate = (double) pipeline.getSuccessfulRuns()
                    / pipeline.getTotalRuns() * 100;
        }

        return PipelineResponse.builder()
                .id(pipeline.getId())
                .name(pipeline.getName())
                .repository(pipeline.getRepository())
                .branch(pipeline.getBranch())
                .provider(pipeline.getProvider())
                .active(pipeline.isActive())
                .totalRuns(pipeline.getTotalRuns())
                .successfulRuns(pipeline.getSuccessfulRuns())
                .failedRuns(pipeline.getFailedRuns())
                .successRate(successRate)
                .lastRunAt(pipeline.getLastRunAt())
                .createdAt(pipeline.getCreatedAt())
                .build();
    }
}