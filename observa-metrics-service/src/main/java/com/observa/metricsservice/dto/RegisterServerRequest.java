package com.observa.metricsservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterServerRequest {

    @NotBlank(message = "Server name is required")
    @Size(min = 2, max = 100)
    private String name;

    @NotBlank(message = "Hostname is required")
    private String hostname;

    @NotBlank(message = "IP address is required")
    @Pattern(
            regexp = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$",
            message = "Invalid IP address format"
    )
    private String ipAddress;

    private String operatingSystem;
    private String osVersion;
    private String location;
    private String environment;
    private String tags;

    @NotNull(message = "Organization ID is required")
    private UUID organizationId;

    private Integer cpuCores;
    private Double totalMemoryGb;
    private Double totalDiskGb;

    @NotBlank(message = "Exporter URL is required")
    private String exporterUrl;
}