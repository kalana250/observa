package com.observa.kubernetesservice.service;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ClusterService {

    private final KubernetesClient client;

    public ClusterService(KubernetesClient client) {
        this.client = client;
    }

    public Map<String, Object> getClusterInfo() {
        Map<String, Object> info = new HashMap<>();
        try {
            System.out.println("Getting cluster info...");

            // Count nodes
            int nodes = client.nodes().list().getItems().size();
            System.out.println("Got nodes: " + nodes);

            // Count pods
            int pods = client.pods().inAnyNamespace()
                    .list().getItems().size();
            System.out.println("Got pods: " + pods);

            // Count deployments
            int deployments = client.apps().deployments()
                    .inAnyNamespace().list().getItems().size();
            System.out.println("Got deployments: " + deployments);

            // Count namespaces
            int namespaces = client.namespaces()
                    .list().getItems().size();
            System.out.println("Got namespaces: " + namespaces);

            // Count running pods
            long runningPods = client.pods().inAnyNamespace()
                    .list().getItems().stream()
                    .filter(p -> "Running".equals(p.getStatus().getPhase()))
                    .count();
            System.out.println("Got running pods: " + runningPods);

            // Count ready nodes
            long readyNodes = client.nodes().list().getItems()
                    .stream()
                    .filter(n -> n.getStatus().getConditions() != null
                            && n.getStatus().getConditions().stream()
                            .anyMatch(c -> "Ready".equals(c.getType())
                                    && "True".equals(c.getStatus())))
                    .count();

            // Get version - safe way
            String version = "Unknown";
            try {
                if (!client.nodes().list().getItems().isEmpty()) {
                    version = client.nodes().list().getItems().get(0)
                            .getStatus().getNodeInfo().getKubeletVersion();
                }
            } catch (Exception ve) {
                System.out.println("Version error: " + ve.getMessage());
            }

            info.put("clusterName", "docker-desktop");
            info.put("version", version);
            info.put("totalNodes", nodes);
            info.put("readyNodes", readyNodes);
            info.put("totalPods", pods);
            info.put("runningPods", runningPods);
            info.put("totalDeployments", deployments);
            info.put("totalNamespaces", namespaces);

            System.out.println("All data collected successfully!");

        } catch (Exception e) {
            System.out.println("==========================================");
            System.out.println("getClusterInfo() FAILED!");
            System.out.println("Error class: " + e.getClass().getName());
            System.out.println("Error message: " + e.getMessage());

            if (e.getCause() != null) {
                System.out.println("Caused by: " +
                        e.getCause().getMessage());
            }

            e.printStackTrace();
            System.out.println("==========================================");

            info.put("error", e.getMessage());
            info.put("clusterName", "Unknown");
            info.put("version", "Unknown");
        }
        return info;
    }
}