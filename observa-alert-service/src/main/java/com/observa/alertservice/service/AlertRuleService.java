package com.observa.alertservice.service;

import com.observa.alertservice.dto.AlertRuleResponse;
import com.observa.alertservice.dto.CreateAlertRuleRequest;
import com.observa.alertservice.model.AlertRule;
import com.observa.alertservice.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertRuleService {

    private final AlertRuleRepository alertRuleRepository;

    @Transactional
    public AlertRuleResponse createRule(
            CreateAlertRuleRequest request) {
        log.info("Creating alert rule: {}", request.getName());

        AlertRule rule = AlertRule.builder()
                .name(request.getName())
                .description(request.getDescription())
                .metricType(request.getMetricType())
                .operator(request.getOperator())
                .thresholdValue(request.getThresholdValue())
                .durationMinutes(request.getDurationMinutes())
                .severity(request.getSeverity())
                .serverId(request.getServerId())
                .organizationId(request.getOrganizationId())
                .enabled(request.isEnabled())
                .notifyEmail(request.isNotifyEmail())
                .notifySlack(request.isNotifySlack())
                .notifySms(request.isNotifySms())
                .notificationEmails(request.getNotificationEmails())
                .cooldownMinutes(request.getCooldownMinutes() != null
                        ? request.getCooldownMinutes() : 15)
                .build();

        AlertRule saved = alertRuleRepository.save(rule);
        return mapToResponse(saved);
    }

    public List<AlertRuleResponse> getAllRules(UUID organizationId) {
        return alertRuleRepository.findByOrganizationId(organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AlertRuleResponse getRuleById(UUID id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rule not found"));
        return mapToResponse(rule);
    }

    @Transactional
    public AlertRuleResponse toggleRule(UUID id) {
        AlertRule rule = alertRuleRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Rule not found"));
        rule.setEnabled(!rule.isEnabled());
        return mapToResponse(alertRuleRepository.save(rule));
    }

    @Transactional
    public void deleteRule(UUID id) {
        if (!alertRuleRepository.existsById(id)) {
            throw new RuntimeException("Rule not found");
        }
        alertRuleRepository.deleteById(id);
        log.info("Rule deleted: {}", id);
    }

    private AlertRuleResponse mapToResponse(AlertRule rule) {
        return AlertRuleResponse.builder()
                .id(rule.getId())
                .name(rule.getName())
                .description(rule.getDescription())
                .metricType(rule.getMetricType())
                .operator(rule.getOperator())
                .thresholdValue(rule.getThresholdValue())
                .durationMinutes(rule.getDurationMinutes())
                .severity(rule.getSeverity())
                .serverId(rule.getServerId())
                .enabled(rule.isEnabled())
                .notifyEmail(rule.isNotifyEmail())
                .notifySlack(rule.isNotifySlack())
                .notifySms(rule.isNotifySms())
                .notificationEmails(rule.getNotificationEmails())
                .cooldownMinutes(rule.getCooldownMinutes())
                .lastTriggeredAt(rule.getLastTriggeredAt())
                .createdAt(rule.getCreatedAt())
                .build();
    }
}