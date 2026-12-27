package com.observa.cicdservice.repository;

import com.observa.cicdservice.model.Pipeline;
import com.observa.cicdservice.model.PipelineProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PipelineRepository
        extends JpaRepository<Pipeline, UUID> {

    Optional<Pipeline> findByRepositoryAndBranch(
            String repository, String branch);

    Optional<Pipeline> findByRepository(String repository);

    List<Pipeline> findByOrganizationIdOrderByCreatedAtDesc(
            UUID organizationId);

    List<Pipeline> findByOrganizationIdAndActiveOrderByCreatedAtDesc(
            UUID organizationId, boolean active);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndActive(
            UUID organizationId, boolean active);

    @Query("SELECT COUNT(p) FROM Pipeline p " +
            "WHERE p.organizationId = :orgId " +
            "AND p.provider = :provider")
    long countByProvider(UUID orgId, PipelineProvider provider);
}