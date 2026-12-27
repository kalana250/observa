package com.observa.containerservice.controller;

import com.observa.containerservice.dto.ApiResponse;
import com.observa.containerservice.dto.ContainerResponse;
import com.observa.containerservice.dto.ContainerStatsResponse;
import com.observa.containerservice.service.ContainerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/containers")
@RequiredArgsConstructor
public class ContainerController {

    private final ContainerService containerService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ContainerResponse>>>
    getAllContainers(@RequestParam UUID organizationId) {
        List<ContainerResponse> containers =
                containerService.getAllContainers(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(containers,
                        "Containers retrieved"));
    }

    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<List<ContainerResponse>>>
    syncContainers(@RequestParam UUID organizationId) {
        List<ContainerResponse> containers =
                containerService.syncContainers(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(containers,
                        "Containers synced"));
    }

    @GetMapping("/{containerId}")
    public ResponseEntity<ApiResponse<ContainerResponse>>
    getContainer(@PathVariable String containerId) {
        ContainerResponse container =
                containerService.getContainerByContainerId(
                        containerId);
        return ResponseEntity.ok(
                ApiResponse.success(container, "Container details"));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<ContainerStatsResponse>>
    getStats(@RequestParam UUID organizationId) {
        ContainerStatsResponse stats =
                containerService.getStats(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(stats, "Container statistics"));
    }

    @PostMapping("/{containerId}/start")
    public ResponseEntity<ApiResponse<Void>> startContainer(
            @PathVariable String containerId) {
        containerService.startContainer(containerId);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Container started"));
    }

    @PostMapping("/{containerId}/stop")
    public ResponseEntity<ApiResponse<Void>> stopContainer(
            @PathVariable String containerId) {
        containerService.stopContainer(containerId);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Container stopped"));
    }

    @PostMapping("/{containerId}/restart")
    public ResponseEntity<ApiResponse<Void>> restartContainer(
            @PathVariable String containerId) {
        containerService.restartContainer(containerId);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Container restarted"));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok(
                "Container Service is running!");
    }
}