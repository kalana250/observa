package com.observa.kubernetesservice.service;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeploymentService {

    private final KubernetesClient client;

    public DeploymentService(KubernetesClient client) {
        this.client = client;
    }

    public List<Map<String, Object>> getAllDeployments() {
        List<Map<String, Object>> deployments = new ArrayList<>();
        try {
            client.apps().deployments().inAnyNamespace()
                    .list().getItems().forEach(d -> {
                        Map<String, Object> deployMap = new HashMap<>();
                        deployMap.put("name", d.getMetadata().getName());
                        deployMap.put("namespace",
                                d.getMetadata().getNamespace());
                        deployMap.put("replicas", d.getSpec().getReplicas());
                        deployMap.put("readyReplicas",
                                d.getStatus().getReadyReplicas());

                        // Get image
                        if (d.getSpec().getTemplate().getSpec()
                                .getContainers() != null
                                && !d.getSpec().getTemplate().getSpec()
                                .getContainers().isEmpty()) {
                            deployMap.put("image", d.getSpec().getTemplate()
                                    .getSpec().getContainers().get(0).getImage());
                        } else {
                            deployMap.put("image", "");
                        }

                        // Get status
                        String status = "Unknown";
                        if (d.getStatus().getReadyReplicas() != null
                                && d.getSpec().getReplicas() != null) {
                            status = d.getStatus().getReadyReplicas()
                                    .equals(d.getSpec().getReplicas())
                                    ? "Healthy" : "Degraded";
                        }
                        deployMap.put("status", status);

                        deployments.add(deployMap);
                    });
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return deployments;
    }

    public boolean scaleDeployment(String namespace, String name,
                                   int replicas) {
        try {
            client.apps().deployments()
                    .inNamespace(namespace)
                    .withName(name)
                    .scale(replicas);
            System.out.println("Scaled " + namespace + "/" + name
                    + " to " + replicas);
            return true;
        } catch (Exception e) {
            System.out.println("Scale failed: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteDeployment(String namespace, String name) {
        try {
            client.apps().deployments()
                    .inNamespace(namespace)
                    .withName(name)
                    .delete();
            System.out.println("Deleted " + namespace + "/" + name);
            return true;
        } catch (Exception e) {
            System.out.println("Delete failed: " + e.getMessage());
            return false;
        }
    }
}