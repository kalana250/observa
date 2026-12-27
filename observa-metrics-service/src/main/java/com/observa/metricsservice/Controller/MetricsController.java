package com.observa.metricsservice.Controller;

import com.observa.metricsservice.dto.ApiResponse;
import com.observa.metricsservice.dto.MetricResponse;
import com.observa.metricsservice.model.MetricSnapshot;
import com.observa.metricsservice.service.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
@Slf4j
public class MetricsController {

    private final MetricsService metricsService;

    @PostMapping("/record")
    public ResponseEntity<ApiResponse<Void>> recordMetric(
            @RequestBody MetricSnapshot snapshot) {

        metricsService.recordMetric(snapshot);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Metric recorded"));
    }

    @GetMapping("/server/{serverId}")
    public ResponseEntity<ApiResponse<List<MetricResponse>>>
    getMetrics(
            @PathVariable UUID serverId,
            @RequestParam(defaultValue = "1h") String timeRange) {

        List<MetricResponse> metrics =
                metricsService.getMetricsByServerId(serverId, timeRange);
        return ResponseEntity.ok(
                ApiResponse.success(metrics,
                        "Metrics retrieved successfully"));
    }

    @GetMapping("/server/{serverId}/latest")
    public ResponseEntity<ApiResponse<MetricResponse>>
    getLatestMetric(@PathVariable UUID serverId) {

        MetricResponse latest =
                metricsService.getLatestMetric(serverId);
        return ResponseEntity.ok(
                ApiResponse.success(latest, "Latest metric"));
    }
}
