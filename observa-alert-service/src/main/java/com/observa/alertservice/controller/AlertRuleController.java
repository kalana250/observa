package com.observa.alertservice.controller;

import com.observa.alertservice.dto.AlertRuleResponse;
import com.observa.alertservice.dto.ApiResponse;
import com.observa.alertservice.dto.CreateAlertRuleRequest;
import com.observa.alertservice.service.AlertRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/alerts/rules")
@RequiredArgsConstructor
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    @PostMapping
    public ResponseEntity<ApiResponse<AlertRuleResponse>> createRule(
            @Valid @RequestBody CreateAlertRuleRequest request) {
        AlertRuleResponse rule = alertRuleService.createRule(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(rule,
                        "Alert rule created"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlertRuleResponse>>>
    getAllRules(@RequestParam UUID organizationId) {
        List<AlertRuleResponse> rules =
                alertRuleService.getAllRules(organizationId);
        return ResponseEntity.ok(
                ApiResponse.success(rules, "Rules retrieved"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertRuleResponse>>
    getRuleById(@PathVariable UUID id) {
        AlertRuleResponse rule = alertRuleService.getRuleById(id);
        return ResponseEntity.ok(
                ApiResponse.success(rule, "Rule retrieved"));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<AlertRuleResponse>>
    toggleRule(@PathVariable UUID id) {
        AlertRuleResponse rule = alertRuleService.toggleRule(id);
        return ResponseEntity.ok(
                ApiResponse.success(rule, "Rule toggled"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRule(
            @PathVariable UUID id) {
        alertRuleService.deleteRule(id);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Rule deleted"));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Alert Service is running!");
    }
}