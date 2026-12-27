package com.observa.containerservice.scheduler;

import com.observa.containerservice.docker.DockerService;
import com.observa.containerservice.model.Container;
import com.observa.containerservice.repository.ContainerRepository;
import com.observa.containerservice.service.ContainerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ContainerMonitorScheduler {

    private final ContainerService containerService;
    private final ContainerRepository containerRepository;
    private final DockerService dockerService;

    // Default org ID for system containers
    // In production, get from auth context
    private static final UUID DEFAULT_ORG_ID =
            UUID.fromString(
                    "00000000-0000-0000-0000-000000000001");

    // Sync containers every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void syncContainers() {
        try {
            log.debug("Syncing Docker containers...");
            containerService.syncContainers(DEFAULT_ORG_ID);
        } catch (Exception e) {
            log.error("Failed to sync containers: {}",
                    e.getMessage());
        }
    }

    // Check for failed containers every minute
    @Scheduled(fixedRate = 60000)
    public void autoRestartFailedContainers() {
        try {
            List<Container> containers =
                    containerRepository.findContainersNeedingRestart();

            for (Container container : containers) {
                if (container.isAutoRestartEnabled() &&
                        container.getRestartCount() < 5) {
                    log.warn("Auto-restarting container: {}",
                            container.getName());
                    try {
                        dockerService.startContainer(
                                container.getContainerId());
                        container.setRestartCount(
                                container.getRestartCount() + 1);
                        containerRepository.save(container);
                    } catch (Exception e) {
                        log.error("Failed to auto-restart: {}",
                                e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            log.error("Auto-restart check failed: {}",
                    e.getMessage());
        }
    }
}