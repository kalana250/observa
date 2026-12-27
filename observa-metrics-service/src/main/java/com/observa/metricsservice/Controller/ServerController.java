package com.observa.metricsservice.Controller;
import com.observa.metricsservice.dto.ApiResponse;
import com.observa.metricsservice.dto.RegisterServerRequest;
import com.observa.metricsservice.dto.ServerResponse;
import com.observa.metricsservice.service.ServerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/metrics/servers")
@RequiredArgsConstructor
@Slf4j
public class ServerController {

    private final ServerService serverService;

    @PostMapping
    public ResponseEntity<ApiResponse<ServerResponse>> registerServer(
            @Valid @RequestBody RegisterServerRequest request) {

        ServerResponse response =
                serverService.registerServer(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response,
                        "Server registered successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ServerResponse>>>
    getAllServers(
            @RequestParam UUID organizationId) {

        List<ServerResponse> servers =
                serverService.getAllServers(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(servers,
                        "Servers retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServerResponse>>
    getServerById(@PathVariable UUID id) {

        ServerResponse response = serverService.getServerById(id);
        return ResponseEntity.ok(
                ApiResponse.success(response,
                        "Server retrieved successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteServer(
            @PathVariable UUID id) {

        serverService.deleteServer(id);
        return ResponseEntity.ok(
                ApiResponse.success(null,
                        "Server deleted successfully"));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok(
                "Metrics Service is running!");
    }
}