package com.observa.metricsservice.scheduler;
import com.observa.metricsservice.model.MetricSnapshot;
import com.observa.metricsservice.model.Server;
import com.observa.metricsservice.repository.ServerRepository;
import com.observa.metricsservice.service.MetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;

@Component
@RequiredArgsConstructor
@Slf4j
public class MetricsCollectorScheduler {

    private final ServerRepository serverRepository;
    private final MetricsService metricsService;
    private final Random random = new Random();

    // Run every 15 seconds
    @Scheduled(fixedRate = 15000)
    public void collectMetrics() {
        List<Server> servers = serverRepository.findAll();

        if (servers.isEmpty()) {
            return;
        }

        log.debug("Collecting metrics for {} servers", servers.size());

        // Java 21 Virtual Threads
        try (var executor =
                     Executors.newVirtualThreadPerTaskExecutor()) {
            servers.forEach(server ->
                    executor.submit(() -> collectServerMetrics(server))
            );
        }
    }

    private void collectServerMetrics(Server server) {
        try {
            // For now generating mock data
            // Later we will integrate with Prometheus
            MetricSnapshot snapshot = generateMockMetrics(server);
            metricsService.recordMetric(snapshot);
        } catch (Exception e) {
            log.error("Failed to collect metrics for server {}: {}",
                    server.getId(), e.getMessage());
        }
    }

    // Mock data generator
    // Replace with real Prometheus scraping later
    private MetricSnapshot generateMockMetrics(Server server) {
        return new MetricSnapshot(
                server.getId(),
                server.getName(),
                20 + random.nextDouble() * 60,
                30 + random.nextDouble() * 50,
                40 + random.nextDouble() * 30,
                (long) (1000000 + random.nextInt(5000000)),
                (long) (500000 + random.nextInt(2000000)),
                0.5 + random.nextDouble() * 3,
                100 + random.nextInt(200),
                Instant.now()
        );
    }
}