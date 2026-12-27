package com.observa.logservice.service;

import com.observa.logservice.dto.LogResponse;
import com.observa.logservice.dto.LogSearchRequest;
import com.observa.logservice.dto.LogStatsResponse;
import com.observa.logservice.model.LogEntry;
import com.observa.logservice.model.LogEvent;
import com.observa.logservice.model.LogLevel;
import com.observa.logservice.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogService {

    private final LogRepository logRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(
            topics = "observa-logs",
            containerFactory = "logEventKafkaListenerContainerFactory"
    )
    public void consumeLog(LogEvent event) {
        try {
            LogEntry entry = LogEntry.builder()
                    .serviceName(event.serviceName())
                    .organizationId(event.organizationId())
                    .level(event.level())
                    .message(event.message())
                    .thread(event.thread())
                    .className(event.className())
                    .methodName(event.methodName())
                    .exception(event.exception())
                    .stackTrace(event.stackTrace())
                    .metadata(event.metadata())
                    .hostname(event.hostname())
                    .requestId(event.requestId())
                    .timestamp(event.timestamp() != null
                            ? event.timestamp() : Instant.now())
                    .build();

            LogEntry saved = logRepository.save(entry);

            // Real-time WebSocket broadcast
            messagingTemplate.convertAndSend(
                    "/topic/logs/" + event.organizationId(),
                    mapToResponse(saved)
            );

            log.debug("Log saved from service: {}",
                    event.serviceName());
        } catch (Exception e) {
            log.error("Failed to save log: {}", e.getMessage());
        }
    }

    public Page<LogResponse> searchLogs(LogSearchRequest request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 50;

        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "timestamp"));

        Page<LogEntry> logs;

        if (request.getSearchText() != null &&
                !request.getSearchText().isEmpty()) {
            logs = logRepository.searchByText(
                    request.getOrganizationId(),
                    request.getSearchText(),
                    pageable);
        } else if (request.getStartTime() != null &&
                request.getEndTime() != null) {
            logs = logRepository.findByOrganizationIdAndTimeRange(
                    request.getOrganizationId(),
                    request.getStartTime(),
                    request.getEndTime(),
                    pageable);
        } else if (request.getLevels() != null &&
                !request.getLevels().isEmpty()) {
            logs = logRepository
                    .findByOrganizationIdAndLevelOrderByTimestampDesc(
                            request.getOrganizationId(),
                            request.getLevels().get(0),
                            pageable);
        } else {
            logs = logRepository
                    .findByOrganizationIdOrderByTimestampDesc(
                            request.getOrganizationId(),
                            pageable);
        }

        return logs.map(this::mapToResponse);
    }

    public List<LogResponse> getRecentLogs(String organizationId) {
        return logRepository
                .findTop100ByOrganizationIdOrderByTimestampDesc(
                        organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public LogStatsResponse getStats(String organizationId) {
        long total = logRepository
                .countByOrganizationId(organizationId);
        long errors = logRepository
                .countByOrganizationIdAndLevel(
                        organizationId, LogLevel.ERROR);
        long warns = logRepository
                .countByOrganizationIdAndLevel(
                        organizationId, LogLevel.WARN);
        long infos = logRepository
                .countByOrganizationIdAndLevel(
                        organizationId, LogLevel.INFO);
        long debugs = logRepository
                .countByOrganizationIdAndLevel(
                        organizationId, LogLevel.DEBUG);

        Map<String, Long> byService = new HashMap<>();
        String[] services = {
                "auth-service", "metrics-service",
                "alert-service", "log-service",
                "container-service", "api-gateway"
        };

        for (String service : services) {
            byService.put(service,
                    logRepository
                            .countByOrganizationIdAndServiceName(
                                    organizationId, service));
        }

        double errorRate = total > 0
                ? (double) errors / total * 100 : 0;

        return LogStatsResponse.builder()
                .totalLogs(total)
                .errorCount(errors)
                .warnCount(warns)
                .infoCount(infos)
                .debugCount(debugs)
                .logsByService(byService)
                .errorRate(errorRate)
                .build();
    }

    public void deleteLog(String id) {
        logRepository.deleteById(id);
        log.info("Log deleted: {}", id);
    }

    private LogResponse mapToResponse(LogEntry entry) {
        return LogResponse.builder()
                .id(entry.getId())
                .serviceName(entry.getServiceName())
                .level(entry.getLevel())
                .message(entry.getMessage())
                .thread(entry.getThread())
                .className(entry.getClassName())
                .methodName(entry.getMethodName())
                .exception(entry.getException())
                .stackTrace(entry.getStackTrace())
                .metadata(entry.getMetadata())
                .timestamp(entry.getTimestamp())
                .hostname(entry.getHostname())
                .requestId(entry.getRequestId())
                .build();
    }
}