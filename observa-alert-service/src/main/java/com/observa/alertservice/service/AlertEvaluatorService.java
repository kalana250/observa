package com.observa.alertservice.service;

import com.observa.alertservice.model.*;
import com.observa.alertservice.notification.EmailNotificationService;
import com.observa.alertservice.notification.SlackNotificationService;
import com.observa.alertservice.repository.AlertRepository;
import com.observa.alertservice.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertEvaluatorService {

    private final AlertRuleRepository alertRuleRepository;
    private final AlertRepository alertRepository;
    private final EmailNotificationService emailService;
    private final SlackNotificationService slackService;

    @KafkaListener(
            topics = "observa-metrics",
            containerFactory = "metricEventKafkaListenerContainerFactory"
    )
    @Transactional
    public void processMetric(MetricEvent event) {
        log.debug("Processing metric for server: {}",
                event.serverName());

        // Get active rules for this server
        List<AlertRule> rules = alertRuleRepository
                .findActiveRulesForServer(event.serverId());

        for (AlertRule rule : rules) {
            evaluateRule(rule, event);
        }
    }

    private void evaluateRule(AlertRule rule, MetricEvent event) {
        double metricValue = getMetricValue(rule.getMetricType(),
                event);

        boolean threshold = isThresholdBreached(
                metricValue,
                rule.getOperator(),
                rule.getThresholdValue());

        if (!threshold) {
            return;
        }

        // Check cooldown
        if (isInCooldown(rule)) {
            return;
        }

        // Trigger alert
        Alert alert = createAlert(rule, event, metricValue);
        sendNotifications(rule, alert);
        updateRuleLastTriggered(rule);

        log.info("Alert triggered: {} for server: {}",
                rule.getName(), event.serverName());
    }

    private double getMetricValue(MetricType type, MetricEvent event) {
        return switch (type) {
            case CPU_USAGE -> event.cpuUsage();
            case MEMORY_USAGE -> event.memoryUsage();
            case DISK_USAGE -> event.diskUsage();
            case NETWORK_IN -> event.networkIn();
            case NETWORK_OUT -> event.networkOut();
            case LOAD_AVERAGE -> event.loadAverage();
            case PROCESS_COUNT -> event.processCount();
            default -> 0.0;
        };
    }

    private boolean isThresholdBreached(
            double value,
            AlertOperator op,
            double threshold) {
        return switch (op) {
            case GREATER_THAN -> value > threshold;
            case GREATER_THAN_OR_EQUAL -> value >= threshold;
            case LESS_THAN -> value < threshold;
            case LESS_THAN_OR_EQUAL -> value <= threshold;
            case EQUAL -> value == threshold;
            case NOT_EQUAL -> value != threshold;
        };
    }

    private boolean isInCooldown(AlertRule rule) {
        if (rule.getLastTriggeredAt() == null) {
            return false;
        }
        LocalDateTime cooldownEnd = rule.getLastTriggeredAt()
                .plusMinutes(rule.getCooldownMinutes());
        return LocalDateTime.now().isBefore(cooldownEnd);
    }

    private Alert createAlert(
            AlertRule rule,
            MetricEvent event,
            double metricValue) {
        Alert alert = Alert.builder()
                .alertRule(rule)
                .serverId(event.serverId())
                .serverName(event.serverName())
                .organizationId(rule.getOrganizationId())
                .metricType(rule.getMetricType())
                .metricValue(metricValue)
                .thresholdValue(rule.getThresholdValue())
                .severity(rule.getSeverity())
                .status(AlertStatus.ACTIVE)
                .message(buildAlertMessage(rule, event, metricValue))
                .notificationSent(false)
                .build();

        return alertRepository.save(alert);
    }

    private String buildAlertMessage(
            AlertRule rule,
            MetricEvent event,
            double value) {
        return String.format(
                "%s on server %s is %.2f, exceeding threshold of %.2f",
                rule.getMetricType(),
                event.serverName(),
                value,
                rule.getThresholdValue()
        );
    }

    private void sendNotifications(AlertRule rule, Alert alert) {
        try {
            if (rule.isNotifyEmail() &&
                    rule.getNotificationEmails() != null) {
                String[] emails = rule.getNotificationEmails()
                        .split(",");
                emailService.sendAlertEmail(alert, emails);
            }

            if (rule.isNotifySlack()) {
                slackService.sendAlertToSlack(alert);
            }

            alert.setNotificationSent(true);
            alertRepository.save(alert);
        } catch (Exception e) {
            log.error("Failed to send notifications: {}",
                    e.getMessage());
        }
    }

    private void updateRuleLastTriggered(AlertRule rule) {
        rule.setLastTriggeredAt(LocalDateTime.now());
        alertRuleRepository.save(rule);
    }
}