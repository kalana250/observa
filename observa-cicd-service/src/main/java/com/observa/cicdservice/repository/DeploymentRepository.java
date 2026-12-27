package com.observa.cicdservice.repository;

import com.observa.cicdservice.model.Deployment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface DeploymentRepository
        extends JpaRepository<Deployment, UUID> {

    List<Deployment> findByOrganizationIdOrderByDeployedAtDesc(
            UUID organizationId);

    @Query("SELECT COUNT(d) FROM Deployment d " +
            "WHERE d.organizationId = :orgId " +
            "AND d.deployedAt >= :startTime")
    long countDeploymentsSince(
            UUID orgId, LocalDateTime startTime);
}