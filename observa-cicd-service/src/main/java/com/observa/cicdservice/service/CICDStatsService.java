package com.observa.cicdservice.service;

import com.observa.cicdservice.dto.CICDStatsResponse;
import com.observa.cicdservice.model.PipelineProvider;
import com.observa.cicdservice.model.PipelineStatus;
import com.observa.cicdservice.repository.DeploymentRepository;
import com.observa.cicdservice.repository.PipelineRepository;
import com.observa.cicdservice.repository.PipelineRunRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CICDStatsService {

    private final PipelineRepository pipelineRepository;
    private final PipelineRunRepository pipelineRunRepository;
    private final DeploymentRepository deploymentRepository;

    public CICDStatsResponse getStats(UUID organizationId) {
        long totalPipelines = pipelineRepository
                .countByOrganizationId(organizationId);
        long activePipelines = pipelineRepository
                .countByOrganizationIdAndActive(
                        organizationId, true);

        long totalRuns = pipelineRunRepository
                .countByOrganizationId(organizationId);
        long successfulRuns = pipelineRunRepository
                .countByOrganizationIdAndStatus(
                        organizationId, PipelineStatus.SUCCESS);
        long failedRuns = pipelineRunRepository
                .countByOrganizationIdAndStatus(
                        organizationId, PipelineStatus.FAILED);

        double successRate = totalRuns > 0
                ? (double) successfulRuns / totalRuns * 100 : 0;

        Double avgDuration = pipelineRunRepository
                .averageDurationByOrg(organizationId);

        long deploymentsToday = deploymentRepository
                .countDeploymentsSince(
                        organizationId,
                        LocalDateTime.now().minusDays(1));

        Map<String, Long> runsByProvider = new HashMap<>();
        for (PipelineProvider provider : PipelineProvider.values()) {
            long count = pipelineRepository.countByProvider(
                    organizationId, provider);
            if (count > 0) {
                runsByProvider.put(provider.name(), count);
            }
        }

        return CICDStatsResponse.builder()
                .totalPipelines(totalPipelines)
                .activePipelines(activePipelines)
                .totalRuns(totalRuns)
                .successfulRuns(successfulRuns)
                .failedRuns(failedRuns)
                .overallSuccessRate(successRate)
                .averageDurationSeconds(
                        avgDuration != null ? avgDuration : 0.0)
                .deploymentsToday(deploymentsToday)
                .runsByProvider(runsByProvider)
                .build();
    }
}