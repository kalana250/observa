package com.observa.alertservice.repository;

import com.observa.alertservice.model.Alert;
import com.observa.alertservice.model.AlertSeverity;
import com.observa.alertservice.model.AlertStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRepository
        extends JpaRepository<Alert, UUID> {

    List<Alert> findByOrganizationIdOrderByTriggeredAtDesc(
            UUID organizationId);

    List<Alert> findByOrganizationIdAndStatusOrderByTriggeredAtDesc(
            UUID organizationId, AlertStatus status);

    List<Alert> findByOrganizationIdAndSeverityOrderByTriggeredAtDesc(
            UUID organizationId, AlertSeverity severity);

    List<Alert> findByServerIdOrderByTriggeredAtDesc(UUID serverId);

    @Query("SELECT COUNT(a) FROM Alert a " +
            "WHERE a.organizationId = :orgId " +
            "AND a.status = :status")
    long countByOrganizationIdAndStatus(
            UUID orgId, AlertStatus status);

    @Query("SELECT a FROM Alert a " +
            "WHERE a.organizationId = :orgId " +
            "AND a.status = 'ACTIVE' " +
            "ORDER BY a.severity DESC, a.triggeredAt DESC")
    List<Alert> findActiveAlerts(UUID orgId);
}