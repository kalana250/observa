package com.observa.alertservice.controller;

import com.observa.alertservice.dto.AlertResponse;
import com.observa.alertservice.dto.ApiResponse;
import com.observa.alertservice.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlertResponse>>>
    getAllAlerts(@RequestParam UUID organizationId) {
        List<AlertResponse> alerts =
                alertService.getAllAlerts(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(alerts, "Alerts retrieved"));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<AlertResponse>>>
    getActiveAlerts(@RequestParam UUID organizationId) {
        List<AlertResponse> alerts =
                alertService.getActiveAlerts(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(alerts, "Active alerts"));
    }

    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<ApiResponse<AlertResponse>>
    acknowledgeAlert(
            @PathVariable UUID id,
            @RequestParam UUID userId) {
        AlertResponse alert =
                alertService.acknowledgeAlert(id, userId);
        return ResponseEntity.ok(
                ApiResponse.success(alert, "Alert acknowledged"));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<AlertResponse>> resolveAlert(
            @PathVariable UUID id) {
        AlertResponse alert = alertService.resolveAlert(id);
        return ResponseEntity.ok(
                ApiResponse.success(alert, "Alert resolved"));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>>
    getStats(@RequestParam UUID organizationId) {
        Map<String, Object> stats = Map.of(
                "activeCount",
                alertService.countActiveAlerts(organizationId)
        );
        return ResponseEntity.ok(
                ApiResponse.success(stats, "Alert statistics"));
    }
}