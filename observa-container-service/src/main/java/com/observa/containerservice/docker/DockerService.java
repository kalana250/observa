package com.observa.containerservice.docker;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.Statistics;
import com.observa.containerservice.model.ContainerStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
@Slf4j
public class DockerService {

    private final DockerClient dockerClient;

    public List<Container> listContainers(boolean showAll) {
        try {
            return dockerClient.listContainersCmd()
                    .withShowAll(showAll)
                    .exec();
        } catch (Exception e) {
            log.error("Failed to list containers: {}",
                    e.getMessage());
            return List.of();
        }
    }

    public InspectContainerResponse inspectContainer(String id) {
        try {
            return dockerClient.inspectContainerCmd(id).exec();
        } catch (Exception e) {
            log.error("Failed to inspect container {}: {}",
                    id, e.getMessage());
            return null;
        }
    }

    public void startContainer(String containerId) {
        try {
            dockerClient.startContainerCmd(containerId).exec();
            log.info("Container started: {}", containerId);
        } catch (Exception e) {
            log.error("Failed to start container {}: {}",
                    containerId, e.getMessage());
            throw new RuntimeException(
                    "Failed to start container: " + e.getMessage());
        }
    }

    public void stopContainer(String containerId) {
        try {
            dockerClient.stopContainerCmd(containerId).exec();
            log.info("Container stopped: {}", containerId);
        } catch (Exception e) {
            log.error("Failed to stop container {}: {}",
                    containerId, e.getMessage());
            throw new RuntimeException(
                    "Failed to stop container: " + e.getMessage());
        }
    }

    public void restartContainer(String containerId) {
        try {
            dockerClient.restartContainerCmd(containerId).exec();
            log.info("Container restarted: {}", containerId);
        } catch (Exception e) {
            log.error("Failed to restart container {}: {}",
                    containerId, e.getMessage());
            throw new RuntimeException(
                    "Failed to restart container: " + e.getMessage());
        }
    }

    public void pauseContainer(String containerId) {
        try {
            dockerClient.pauseContainerCmd(containerId).exec();
            log.info("Container paused: {}", containerId);
        } catch (Exception e) {
            log.error("Failed to pause container {}: {}",
                    containerId, e.getMessage());
            throw new RuntimeException(
                    "Failed to pause container: " + e.getMessage());
        }
    }

    public void unpauseContainer(String containerId) {
        try {
            dockerClient.unpauseContainerCmd(containerId).exec();
            log.info("Container unpaused: {}", containerId);
        } catch (Exception e) {
            log.error("Failed to unpause container {}: {}",
                    containerId, e.getMessage());
            throw new RuntimeException(
                    "Failed to unpause container: " + e.getMessage());
        }
    }

    public ContainerStats getContainerStats(String containerId,
                                            String containerName) {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<Statistics> statsRef =
                    new AtomicReference<>();

            dockerClient.statsCmd(containerId)
                    .exec(new ResultCallback.Adapter<Statistics>() {
                        @Override
                        public void onNext(Statistics stats) {
                            statsRef.set(stats);
                            latch.countDown();
                        }
                    });

            latch.await(5, TimeUnit.SECONDS);
            Statistics stats = statsRef.get();

            if (stats == null) {
                return null;
            }

            return buildContainerStats(
                    containerId, containerName, stats);
        } catch (Exception e) {
            log.error("Failed to get stats for container {}: {}",
                    containerId, e.getMessage());
            return null;
        }
    }

    private ContainerStats buildContainerStats(
            String containerId,
            String containerName,
            Statistics stats) {

        double cpuPercent = calculateCpuPercent(stats);
        long memUsage = stats.getMemoryStats() != null
                && stats.getMemoryStats().getUsage() != null
                ? stats.getMemoryStats().getUsage() : 0;
        long memLimit = stats.getMemoryStats() != null
                && stats.getMemoryStats().getLimit() != null
                ? stats.getMemoryStats().getLimit() : 1;
        double memPercent = memLimit > 0
                ? ((double) memUsage / memLimit) * 100 : 0;

        return new ContainerStats(
                containerId,
                containerName,
                cpuPercent,
                memUsage,
                memLimit,
                memPercent,
                getNetworkRx(stats),
                getNetworkTx(stats),
                0L, 0L,
                getPids(stats),
                Instant.now()
        );
    }

    private double calculateCpuPercent(Statistics stats) {
        try {
            if (stats.getCpuStats() == null ||
                    stats.getPreCpuStats() == null) {
                return 0.0;
            }

            long cpuDelta = stats.getCpuStats()
                    .getCpuUsage().getTotalUsage() -
                    stats.getPreCpuStats()
                            .getCpuUsage().getTotalUsage();
            long systemDelta = stats.getCpuStats()
                    .getSystemCpuUsage() -
                    stats.getPreCpuStats().getSystemCpuUsage();

            if (systemDelta > 0 && cpuDelta > 0) {
                int onlineCpus = stats.getCpuStats()
                        .getOnlineCpus() != null
                        ? stats.getCpuStats().getOnlineCpus().intValue() : 1;
                return ((double) cpuDelta / systemDelta)
                        * onlineCpus * 100;
            }
        } catch (Exception e) {
            log.warn("Could not calculate CPU: {}", e.getMessage());
        }
        return 0.0;
    }

    private long getNetworkRx(Statistics stats) {
        try {
            if (stats.getNetworks() != null &&
                    !stats.getNetworks().isEmpty()) {
                return stats.getNetworks().values().stream()
                        .mapToLong(n -> n.getRxBytes() != null
                                ? n.getRxBytes() : 0)
                        .sum();
            }
        } catch (Exception e) {
            log.warn("Could not get network rx");
        }
        return 0L;
    }

    private long getNetworkTx(Statistics stats) {
        try {
            if (stats.getNetworks() != null &&
                    !stats.getNetworks().isEmpty()) {
                return stats.getNetworks().values().stream()
                        .mapToLong(n -> n.getTxBytes() != null
                                ? n.getTxBytes() : 0)
                        .sum();
            }
        } catch (Exception e) {
            log.warn("Could not get network tx");
        }
        return 0L;
    }

    private int getPids(Statistics stats) {
        try {
            if (stats.getPidsStats() != null &&
                    stats.getPidsStats().getCurrent() != null) {
                return stats.getPidsStats().getCurrent().intValue();
            }
        } catch (Exception e) {
            log.warn("Could not get pids");
        }
        return 0;
    }
}