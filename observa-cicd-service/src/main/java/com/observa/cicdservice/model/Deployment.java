package com.observa.cicdservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "deployments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deployment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "pipeline_run_id")
    private PipelineRun pipelineRun;

    @Column(name = "environment", nullable = false, length = 50)
    private String environment;

    @Column(name = "version", length = 100)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DeploymentStatus status;

    @Column(name = "deployed_by", length = 200)
    private String deployedBy;

    @Column(name = "rollback_available")
    private boolean rollbackAvailable;

    @Column(name = "deployment_url", length = 500)
    private String deploymentUrl;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @CreationTimestamp
    @Column(name = "deployed_at", updatable = false)
    private LocalDateTime deployedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}