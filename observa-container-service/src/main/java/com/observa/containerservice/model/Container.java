package com.observa.containerservice.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "containers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Container {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "container_id", unique = true, nullable = false)
    private String containerId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "image", nullable = false)
    private String image;

    @Column(name = "image_tag")
    private String imageTag;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ContainerStatus status;

    @Column(name = "state")
    private String state;

    @Column(name = "ports", length = 500)
    private String ports;

    @Column(name = "command", length = 500)
    private String command;

    @Column(name = "host_server")
    private String hostServer;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "restart_count")
    private Integer restartCount;

    @Column(name = "auto_restart_enabled")
    private boolean autoRestartEnabled;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "labels", length = 1000)
    private String labels;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}