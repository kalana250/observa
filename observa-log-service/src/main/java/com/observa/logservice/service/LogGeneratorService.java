package com.observa.logservice.service;

import com.observa.logservice.model.LogEntry;
import com.observa.logservice.model.LogLevel;
import com.observa.logservice.repository.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;

// Generates mock logs for testing
// Remove or disable in production
@Service
@RequiredArgsConstructor
@Slf4j
public class LogGeneratorService {

    private final LogRepository logRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final Random random = new Random();

    private final String[] services = {
            "auth-service", "metrics-service",
            "alert-service", "container-service",
            "api-gateway"
    };

    private final String[] infoMessages = {
            "User logged in successfully",
            "Metric collected from server",
            "Request processed in 145ms",
            "Cache hit for user profile",
            "Health check passed"
    };

    private final String[] warnMessages = {
            "Slow database query detected",
            "Memory usage above 75%",
            "Connection pool nearly exhausted",
            "Retry attempt 2 of 3"
    };

    private final String[] errorMessages = {
            "Database connection failed",
            "Authentication failed for user",
            "Timeout while calling external service",
            "NullPointerException in service layer",
            "Failed to send notification"
    };

    // Generate logs every 10 seconds (for demo purposes)
    @Scheduled(fixedRate = 10000)
    public void generateMockLogs() {
        // Generate 3-5 logs per cycle
        int count = 3 + random.nextInt(3);

        for (int i = 0; i < count; i++) {
            LogEntry entry = generateRandomLog();
            logRepository.save(entry);

            messagingTemplate.convertAndSend(
                    "/topic/logs/" + entry.getOrganizationId(),
                    entry
            );
        }
    }

    private LogEntry generateRandomLog() {
        LogLevel level = getRandomLevel();
        String message = getRandomMessage(level);
        String service = services[random.nextInt(services.length)];

        return LogEntry.builder()
                .serviceName(service)
                .organizationId("default-org")
                .level(level)
                .message(message)
                .thread("Thread-" + random.nextInt(10))
                .className("com.observa." + service + ".Service")
                .methodName("processRequest")
                .hostname("server-" + (random.nextInt(3) + 1))
                .requestId("req-" + random.nextInt(10000))
                .timestamp(Instant.now())
                .build();
    }

    private LogLevel getRandomLevel() {
        int chance = random.nextInt(100);
        if (chance < 60) return LogLevel.INFO;
        if (chance < 80) return LogLevel.DEBUG;
        if (chance < 95) return LogLevel.WARN;
        return LogLevel.ERROR;
    }

    private String getRandomMessage(LogLevel level) {
        return switch (level) {
            case ERROR, FATAL ->
                    errorMessages[random.nextInt(errorMessages.length)];
            case WARN ->
                    warnMessages[random.nextInt(warnMessages.length)];
            default ->
                    infoMessages[random.nextInt(infoMessages.length)];
        };
    }
}