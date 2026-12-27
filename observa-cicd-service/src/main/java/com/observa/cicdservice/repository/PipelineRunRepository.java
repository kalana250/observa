package com.observa.cicdservice.repository;

import com.observa.cicdservice.model.PipelineRun;
import com.observa.cicdservice.model.PipelineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PipelineRunRepository
        extends JpaRepository<PipelineRun, UUID> {

    Optional<PipelineRun> findByExternalRunId(String externalRunId);

    @Query("SELECT pr FROM PipelineRun pr " +
            "JOIN FETCH pr.pipeline p " +
            "WHERE p.id = :pipelineId " +
            "ORDER BY pr.createdAt DESC")
    Page<PipelineRun> findByPipelineIdOrderByCreatedAtDesc(
            UUID pipelineId, Pageable pageable);

    @Query("SELECT pr FROM PipelineRun pr " +
            "JOIN FETCH pr.pipeline p " +
            "WHERE p.organizationId = :organizationId " +
            "ORDER BY pr.createdAt DESC")
    List<PipelineRun> findTop20ByOrganizationId(
            UUID organizationId);

    @Query("SELECT pr FROM PipelineRun pr " +
            "JOIN FETCH pr.pipeline p " +
            "WHERE p.organizationId = :orgId " +
            "AND pr.status = :status " +
            "ORDER BY pr.createdAt DESC")
    List<PipelineRun> findByOrgAndStatus(
            UUID orgId, PipelineStatus status);

    @Query("SELECT COUNT(pr) FROM PipelineRun pr " +
            "WHERE pr.pipeline.organizationId = :orgId")
    long countByOrganizationId(UUID orgId);

    @Query("SELECT COUNT(pr) FROM PipelineRun pr " +
            "WHERE pr.pipeline.organizationId = :orgId " +
            "AND pr.status = :status")
    long countByOrganizationIdAndStatus(
            UUID orgId, PipelineStatus status);

    @Query("SELECT AVG(pr.durationSeconds) FROM PipelineRun pr " +
            "WHERE pr.pipeline.organizationId = :orgId " +
            "AND pr.durationSeconds IS NOT NULL")
    Double averageDurationByOrg(UUID orgId);
}