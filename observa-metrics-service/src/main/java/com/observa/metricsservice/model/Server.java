package com.observa.metricsservice.model;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "servers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Server {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "hostname", nullable = false, length = 255)
    private String hostname;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "operating_system", length = 50)
    private String operatingSystem;

    @Column(name = "os_version", length = 50)
    private String osVersion;

    @Column(name = "location", length = 100)
    private String location;

    @Column(name = "environment", length = 50)
    private String environment;

    @Column(name = "tags", length = 500)
    private String tags;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ServerStatus status;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "cpu_cores")
    private Integer cpuCores;

    @Column(name = "total_memory_gb")
    private Double totalMemoryGb;

    @Column(name = "total_disk_gb")
    private Double totalDiskGb;

    @Column(name = "last_seen_at")
    private LocalDateTime lastSeenAt;

    @Column(name = "exporter_url")
    private String exporterUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
