package com.observa.containerservice.repository;

import com.observa.containerservice.model.Container;
import com.observa.containerservice.model.ContainerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContainerRepository
        extends JpaRepository<Container, UUID> {

    Optional<Container> findByContainerId(String containerId);

    boolean existsByContainerId(String containerId);

    List<Container> findByOrganizationIdOrderByCreatedAtDesc(
            UUID organizationId);

    List<Container> findByOrganizationIdAndStatus(
            UUID organizationId, ContainerStatus status);

    long countByOrganizationIdAndStatus(
            UUID organizationId, ContainerStatus status);

    @Query("SELECT c FROM Container c " +
            "WHERE c.organizationId = :orgId " +
            "AND c.restartCount > 3")
    List<Container> findUnhealthyContainers(UUID orgId);

    @Query("SELECT c FROM Container c " +
            "WHERE c.autoRestartEnabled = true " +
            "AND c.status IN (com.observa.containerservice.model.ContainerStatus.STOPPED, " +
            "com.observa.containerservice.model.ContainerStatus.EXITED, " +
            "com.observa.containerservice.model.ContainerStatus.DEAD)")
    List<Container> findContainersNeedingRestart();
}