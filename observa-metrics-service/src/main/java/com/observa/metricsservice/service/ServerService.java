package com.observa.metricsservice.service;

import com.observa.metricsservice.dto.RegisterServerRequest;
import com.observa.metricsservice.dto.ServerResponse;
import com.observa.metricsservice.model.Server;
import com.observa.metricsservice.model.ServerStatus;
import com.observa.metricsservice.repository.ServerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServerService {

    private final ServerRepository serverRepository;

    @Transactional
    public ServerResponse registerServer(
            RegisterServerRequest request) {
        log.info("Registering server: {}", request.getHostname());

        // Check duplicates
        if (serverRepository.existsByHostname(request.getHostname())) {
            throw new RuntimeException(
                    "Server with this hostname already exists");
        }

        if (serverRepository.existsByIpAddress(request.getIpAddress())) {
            throw new RuntimeException(
                    "Server with this IP address already exists");
        }

        // Create server
        Server server = Server.builder()
                .name(request.getName())
                .hostname(request.getHostname())
                .ipAddress(request.getIpAddress())
                .operatingSystem(request.getOperatingSystem())
                .osVersion(request.getOsVersion())
                .location(request.getLocation())
                .environment(request.getEnvironment())
                .tags(request.getTags())
                .status(ServerStatus.HEALTHY)
                .organizationId(request.getOrganizationId())
                .cpuCores(request.getCpuCores())
                .totalMemoryGb(request.getTotalMemoryGb())
                .totalDiskGb(request.getTotalDiskGb())
                .exporterUrl(request.getExporterUrl())
                .lastSeenAt(LocalDateTime.now())
                .build();

        Server saved = serverRepository.save(server);
        log.info("Server registered: {}", saved.getId());

        return mapToResponse(saved);
    }

    public List<ServerResponse> getAllServers(UUID organizationId) {
        return serverRepository
                .findAllByOrganization(organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ServerResponse getServerById(UUID id) {
        Server server = serverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Server not found"));
        return mapToResponse(server);
    }

    @Transactional
    public void updateServerStatus(UUID id, ServerStatus status) {
        Server server = serverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Server not found"));
        server.setStatus(status);
        server.setLastSeenAt(LocalDateTime.now());
        serverRepository.save(server);
    }

    @Transactional
    public void deleteServer(UUID id) {
        Server server = serverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Server not found"));
        serverRepository.delete(server);
        log.info("Server deleted: {}", id);
    }

    @Transactional
    public ServerResponse updateLastSeen(UUID id) {
        Server server = serverRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Server not found"));
        server.setLastSeenAt(LocalDateTime.now());
        return mapToResponse(serverRepository.save(server));
    }

    private ServerResponse mapToResponse(Server server) {
        return ServerResponse.builder()
                .id(server.getId())
                .name(server.getName())
                .hostname(server.getHostname())
                .ipAddress(server.getIpAddress())
                .operatingSystem(server.getOperatingSystem())
                .osVersion(server.getOsVersion())
                .location(server.getLocation())
                .environment(server.getEnvironment())
                .tags(server.getTags())
                .status(server.getStatus())
                .cpuCores(server.getCpuCores())
                .totalMemoryGb(server.getTotalMemoryGb())
                .totalDiskGb(server.getTotalDiskGb())
                .lastSeenAt(server.getLastSeenAt())
                .createdAt(server.getCreatedAt())
                .build();
    }
}