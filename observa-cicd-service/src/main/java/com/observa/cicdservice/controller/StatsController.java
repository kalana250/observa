package com.observa.cicdservice.controller;

import com.observa.cicdservice.dto.ApiResponse;
import com.observa.cicdservice.dto.CICDStatsResponse;
import com.observa.cicdservice.service.CICDStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/cicd/stats")
@RequiredArgsConstructor
public class StatsController {

    private final CICDStatsService statsService;

    @GetMapping
    public ResponseEntity<ApiResponse<CICDStatsResponse>> getStats(
            @RequestParam UUID organizationId) {
        CICDStatsResponse stats =
                statsService.getStats(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(stats, "Statistics retrieved"));
    }
}