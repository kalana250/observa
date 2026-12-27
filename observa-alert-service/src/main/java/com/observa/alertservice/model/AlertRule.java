package com.observa.alertservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
// ...existing code... (removed incorrect import that referenced Spring JMX MetricType)

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "alert_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "metric_type", nullable = false)
    private MetricType metricType;

    @Enumerated(EnumType.STRING)
    @Column(name = "operator", nullable = false)
    private AlertOperator operator;

    @Column(name = "threshold_value", nullable = false)
    private Double thresholdValue;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private AlertSeverity severity;

    @Column(name = "server_id")
    private UUID serverId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "is_enabled")
    private boolean enabled;

    @Column(name = "notify_email")
    private boolean notifyEmail;

    @Column(name = "notify_slack")
    private boolean notifySlack;

    @Column(name = "notify_sms")
    private boolean notifySms;

    @Column(name = "notification_emails", length = 500)
    private String notificationEmails;

    @Column(name = "cooldown_minutes")
    private Integer cooldownMinutes;

    @Column(name = "last_triggered_at")
    private LocalDateTime lastTriggeredAt;

    @Column(name = "created_by")
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}