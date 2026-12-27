package com.observa.containerservice.service;

import com.github.dockerjava.api.model.Container;
import com.observa.containerservice.docker.DockerService;
import com.observa.containerservice.dto.ContainerResponse;
import com.observa.containerservice.dto.ContainerStatsResponse;
import com.observa.containerservice.model.ContainerStatus;
import com.observa.containerservice.repository.ContainerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContainerService {

    private final DockerService dockerService;
    private final ContainerRepository containerRepository;

    @Transactional
    public List<ContainerResponse> syncContainers(
            UUID organizationId) {
        List<Container> dockerContainers =
                dockerService.listContainers(true);

        List<ContainerResponse> responses = new ArrayList<>();

        for (Container dc : dockerContainers) {
            com.observa.containerservice.model.Container container =
                    containerRepository.findByContainerId(dc.getId())
                            .orElse(new com.observa.containerservice
                                    .model.Container());

            container.setContainerId(dc.getId());
            container.setName(dc.getNames()[0].replace("/", ""));
            container.setImage(dc.getImage());
            container.setImageTag(extractImageTag(dc.getImage()));
            container.setStatus(mapStatus(dc.getState()));
            container.setState(dc.getStatus());
            container.setPorts(formatPorts(dc));
            container.setCommand(dc.getCommand());
            container.setHostServer("localhost");
            container.setOrganizationId(organizationId);
            container.setLastSeenAt(LocalDateTime.now());

            if (container.getRestartCount() == null) {
                container.setRestartCount(0);
            }
            if (container.getStartedAt() == null &&
                    "RUNNING".equals(container.getStatus().name())) {
                container.setStartedAt(LocalDateTime.now());
            }

            com.observa.containerservice.model.Container saved =
                    containerRepository.save(container);
            responses.add(mapToResponse(saved));
        }

        return responses;
    }

    public List<ContainerResponse> getAllContainers(
            UUID organizationId) {
        return containerRepository
                .findByOrganizationIdOrderByCreatedAtDesc(
                        organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ContainerResponse getContainerByContainerId(
            String containerId) {
        com.observa.containerservice.model.Container container =
                containerRepository.findByContainerId(containerId)
                        .orElseThrow(() ->
                                new RuntimeException("Container not found"));
        return mapToResponse(container);
    }

    public ContainerStatsResponse getStats(UUID organizationId) {
        long total = containerRepository
                .findByOrganizationIdOrderByCreatedAtDesc(
                        organizationId).size();
        long running = containerRepository
                .countByOrganizationIdAndStatus(
                        organizationId, ContainerStatus.RUNNING);
        long stopped = containerRepository
                .countByOrganizationIdAndStatus(
                        organizationId, ContainerStatus.STOPPED);
        long restarting = containerRepository
                .countByOrganizationIdAndStatus(
                        organizationId, ContainerStatus.RESTARTING);
        long unhealthy = containerRepository
                .findUnhealthyContainers(organizationId).size();

        Map<String, Long> byImage =
                containerRepository
                        .findByOrganizationIdOrderByCreatedAtDesc(
                                organizationId)
                        .stream()
                        .collect(java.util.stream.Collectors.groupingBy(
                                c -> c.getImage(),
                                java.util.stream.Collectors.counting()
                        ));

        return ContainerStatsResponse.builder()
                .totalContainers(total)
                .runningContainers(running)
                .stoppedContainers(stopped)
                .restartingContainers(restarting)
                .unhealthyContainers(unhealthy)
                .containersByImage(byImage)
                .build();
    }

    public void startContainer(String containerId) {
        dockerService.startContainer(containerId);
    }

    public void stopContainer(String containerId) {
        dockerService.stopContainer(containerId);
    }

    public void restartContainer(String containerId) {
        dockerService.restartContainer(containerId);

        containerRepository.findByContainerId(containerId)
                .ifPresent(c -> {
                    c.setRestartCount(c.getRestartCount() + 1);
                    containerRepository.save(c);
                });
    }

    private ContainerStatus mapStatus(String dockerState) {
        if (dockerState == null) return ContainerStatus.UNKNOWN;
        return switch (dockerState.toLowerCase()) {
            case "running" -> ContainerStatus.RUNNING;
            case "exited" -> ContainerStatus.EXITED;
            case "paused" -> ContainerStatus.PAUSED;
            case "restarting" -> ContainerStatus.RESTARTING;
            case "dead" -> ContainerStatus.DEAD;
            case "created" -> ContainerStatus.CREATED;
            default -> ContainerStatus.UNKNOWN;
        };
    }

    private String extractImageTag(String image) {
        if (image == null) return "latest";
        int colonIndex = image.lastIndexOf(":");
        return colonIndex > 0
                ? image.substring(colonIndex + 1) : "latest";
    }

    private String formatPorts(Container container) {
        if (container.getPorts() == null ||
                container.getPorts().length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (var port : container.getPorts()) {
            if (port.getPublicPort() != null) {
                sb.append(port.getPublicPort())
                        .append(":")
                        .append(port.getPrivatePort())
                        .append(", ");
            }
        }
        String result = sb.toString();
        return result.isEmpty() ? "" :
                result.substring(0, result.length() - 2);
    }

    private ContainerResponse mapToResponse(
            com.observa.containerservice.model.Container c) {
        return ContainerResponse.builder()
                .id(c.getId())
                .containerId(c.getContainerId())
                .name(c.getName())
                .image(c.getImage())
                .imageTag(c.getImageTag())
                .status(c.getStatus())
                .state(c.getState())
                .ports(c.getPorts())
                .command(c.getCommand())
                .hostServer(c.getHostServer())
                .restartCount(c.getRestartCount())
                .autoRestartEnabled(c.isAutoRestartEnabled())
                .lastSeenAt(c.getLastSeenAt())
                .startedAt(c.getStartedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }
}