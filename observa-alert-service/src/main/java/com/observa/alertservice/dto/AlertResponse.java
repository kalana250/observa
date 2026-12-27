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
public class AlertResponse {
    private UUID id;
    private UUID alertRuleId;
    private String alertRuleName;
    private UUID serverId;
    private String serverName;
    private MetricType metricType;
    private Double metricValue;
    private Double thresholdValue;
    private AlertSeverity severity;
    private String message;
    private AlertStatus status;
    private LocalDateTime triggeredAt;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime resolvedAt;
    private boolean notificationSent;
}