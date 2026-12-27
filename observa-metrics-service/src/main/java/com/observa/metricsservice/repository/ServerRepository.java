package com.observa.metricsservice.repository;

import com.observa.metricsservice.model.Server;
import com.observa.metricsservice.model.ServerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ServerRepository extends JpaRepository<Server, UUID> {

    Optional<Server> findByHostname(String hostname);

    Optional<Server> findByIpAddress(String ipAddress);

    boolean existsByHostname(String hostname);

    boolean existsByIpAddress(String ipAddress);

    List<Server> findByOrganizationId(UUID organizationId);

    List<Server> findByOrganizationIdAndStatus(
            UUID organizationId,
            ServerStatus status);

    @Query("SELECT s FROM Server s WHERE s.organizationId = :orgId " +
            "ORDER BY s.createdAt DESC")
    List<Server> findAllByOrganization(UUID orgId);

    @Query("SELECT COUNT(s) FROM Server s " +
            "WHERE s.organizationId = :orgId AND s.status = :status")
    long countByOrganizationIdAndStatus(
            UUID orgId,
            ServerStatus status);
}