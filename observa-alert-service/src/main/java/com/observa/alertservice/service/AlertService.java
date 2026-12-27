package com.observa.alertservice.service;

import com.observa.alertservice.dto.AlertResponse;
import com.observa.alertservice.model.Alert;
import com.observa.alertservice.model.AlertStatus;
import com.observa.alertservice.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;

    public List<AlertResponse> getAllAlerts(UUID organizationId) {
        return alertRepository
                .findByOrganizationIdOrderByTriggeredAtDesc(
                        organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<AlertResponse> getActiveAlerts(UUID organizationId) {
        return alertRepository.findActiveAlerts(organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public AlertResponse acknowledgeAlert(UUID alertId, UUID userId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() ->
                        new RuntimeException("Alert not found"));

        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedBy(userId);
        alert.setAcknowledgedAt(LocalDateTime.now());

        return mapToResponse(alertRepository.save(alert));
    }

    @Transactional
    public AlertResponse resolveAlert(UUID alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() ->
                        new RuntimeException("Alert not found"));

        alert.setStatus(AlertStatus.RESOLVED);
        alert.setResolvedAt(LocalDateTime.now());

        return mapToResponse(alertRepository.save(alert));
    }

    public long countActiveAlerts(UUID organizationId) {
        return alertRepository.countByOrganizationIdAndStatus(
                organizationId, AlertStatus.ACTIVE);
    }

    private AlertResponse mapToResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .alertRuleId(alert.getAlertRule().getId())
                .alertRuleName(alert.getAlertRule().getName())
                .serverId(alert.getServerId())
                .serverName(alert.getServerName())
                .metricType(alert.getMetricType())
                .metricValue(alert.getMetricValue())
                .thresholdValue(alert.getThresholdValue())
                .severity(alert.getSeverity())
                .message(alert.getMessage())
                .status(alert.getStatus())
                .triggeredAt(alert.getTriggeredAt())
                .acknowledgedAt(alert.getAcknowledgedAt())
                .resolvedAt(alert.getResolvedAt())
                .notificationSent(alert.isNotificationSent())
                .build();
    }
}
