package com.observa.alertservice.dto;

import com.observa.alertservice.model.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRuleResponse {
    private UUID id;
    private String name;
    private String description;
    private MetricType metricType;
    private AlertOperator operator;
    private Double thresholdValue;
    private Integer durationMinutes;
    private AlertSeverity severity;
    private UUID serverId;
    private boolean enabled;
    private boolean notifyEmail;
    private boolean notifySlack;
    private boolean notifySms;
    private String notificationEmails;
    private Integer cooldownMinutes;
    private LocalDateTime lastTriggeredAt;
    private LocalDateTime createdAt;
}