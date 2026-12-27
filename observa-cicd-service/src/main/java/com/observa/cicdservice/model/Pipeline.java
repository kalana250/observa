package com.observa.cicdservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pipelines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pipeline {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "repository", nullable = false, length = 500)
    private String repository;

    @Column(name = "branch", length = 100)
    private String branch;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    private PipelineProvider provider;

    @Column(name = "webhook_url", length = 500)
    private String webhookUrl;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "is_active")
    private boolean active;

    @Column(name = "total_runs")
    private Integer totalRuns;

    @Column(name = "successful_runs")
    private Integer successfulRuns;

    @Column(name = "failed_runs")
    private Integer failedRuns;

    @Column(name = "last_run_at")
    private LocalDateTime lastRunAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
