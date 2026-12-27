package com.observa.alertservice.repository;

import com.observa.alertservice.model.AlertRule;
import com.observa.alertservice.model.MetricType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRuleRepository
        extends JpaRepository<AlertRule, UUID> {

    List<AlertRule> findByOrganizationId(UUID organizationId);

    List<AlertRule> findByOrganizationIdAndEnabled(
            UUID organizationId, boolean enabled);

    @Query("SELECT ar FROM AlertRule ar " +
            "WHERE ar.enabled = true " +
            "AND (ar.serverId IS NULL OR ar.serverId = :serverId)")
    List<AlertRule> findActiveRulesForServer(UUID serverId);

    @Query("SELECT ar FROM AlertRule ar " +
            "WHERE ar.enabled = true " +
            "AND ar.metricType = :metricType")
    List<AlertRule> findActiveRulesByMetricType(
            MetricType metricType);
}