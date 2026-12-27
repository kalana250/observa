package com.observa.alertservice.dto;

import com.observa.alertservice.model.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAlertRuleRequest {

    @NotBlank(message = "Rule name is required")
    @Size(min = 2, max = 100)
    private String name;

    private String description;

    @NotNull(message = "Metric type is required")
    private MetricType metricType;

    @NotNull(message = "Operator is required")
    private AlertOperator operator;

    @NotNull(message = "Threshold value is required")
    @Min(0)
    private Double thresholdValue;

    @Min(1)
    private Integer durationMinutes;

    @NotNull(message = "Severity is required")
    private AlertSeverity severity;

    private UUID serverId;

    @NotNull(message = "Organization ID is required")
    private UUID organizationId;

    private boolean enabled;
    private boolean notifyEmail;
    private boolean notifySlack;
    private boolean notifySms;
    private String notificationEmails;

    @Min(1)
    private Integer cooldownMinutes;
}