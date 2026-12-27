package com.observa.logservice.controller;

import com.observa.logservice.dto.ApiResponse;
import com.observa.logservice.dto.LogResponse;
import com.observa.logservice.dto.LogSearchRequest;
import com.observa.logservice.dto.LogStatsResponse;
import com.observa.logservice.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<Page<LogResponse>>>
    searchLogs(@RequestBody LogSearchRequest request) {
        Page<LogResponse> logs = logService.searchLogs(request);
        return ResponseEntity.ok(
                ApiResponse.success(logs, "Logs retrieved"));
    }

    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<LogResponse>>>
    getRecentLogs(@RequestParam String organizationId) {
        List<LogResponse> logs =
                logService.getRecentLogs(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(logs, "Recent logs"));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<LogStatsResponse>>
    getStats(@RequestParam String organizationId) {
        LogStatsResponse stats =
                logService.getStats(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(stats, "Log statistics"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLog(
            @PathVariable String id) {
        logService.deleteLog(id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Log deleted"));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Log Service is running!");
    }
}