package com.observa.kubernetesservice.service;

import io.fabric8.kubernetes.client.KubernetesClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PodService {

    private final KubernetesClient client;

    public PodService(KubernetesClient client) {
        this.client = client;
    }

    public List<Map<String, Object>> getAllPods() {
        List<Map<String, Object>> pods = new ArrayList<>();
        try {
            client.pods().inAnyNamespace().list().getItems()
                    .forEach(pod -> {
                        Map<String, Object> podMap = new HashMap<>();
                        podMap.put("name", pod.getMetadata().getName());
                        podMap.put("namespace",
                                pod.getMetadata().getNamespace());
                        podMap.put("status", pod.getStatus().getPhase());
                        podMap.put("nodeName", pod.getSpec().getNodeName());
                        podMap.put("podIp", pod.getStatus().getPodIP());

                        // Get image
                        if (pod.getSpec().getContainers() != null
                                && !pod.getSpec().getContainers().isEmpty()) {
                            podMap.put("image", pod.getSpec()
                                    .getContainers().get(0).getImage());
                        } else {
                            podMap.put("image", "");
                        }

                        // Get restart count
                        int restarts = 0;
                        if (pod.getStatus().getContainerStatuses() != null
                                && !pod.getStatus().getContainerStatuses()
                                .isEmpty()) {
                            restarts = pod.getStatus().getContainerStatuses()
                                    .get(0).getRestartCount();
                        }
                        podMap.put("restartCount", restarts);

                        // Check if ready
                        boolean ready = false;
                        if (pod.getStatus().getConditions() != null) {
                            ready = pod.getStatus().getConditions().stream()
                                    .anyMatch(c -> "Ready".equals(c.getType())
                                            && "True".equals(c.getStatus()));
                        }
                        podMap.put("ready", ready);

                        pods.add(podMap);
                    });
        } catch (Exception e) {
            System.out.println("Error getting pods: " + e.getMessage());
        }
        return pods;
    }

    public List<Map<String, Object>> getPodsByNamespace(String namespace) {
        List<Map<String, Object>> pods = new ArrayList<>();
        try {
            client.pods().inNamespace(namespace).list().getItems()
                    .forEach(pod -> {
                        Map<String, Object> podMap = new HashMap<>();
                        podMap.put("name", pod.getMetadata().getName());
                        podMap.put("namespace",
                                pod.getMetadata().getNamespace());
                        podMap.put("status", pod.getStatus().getPhase());
                        podMap.put("nodeName", pod.getSpec().getNodeName());
                        podMap.put("podIp", pod.getStatus().getPodIP());

                        if (pod.getSpec().getContainers() != null
                                && !pod.getSpec().getContainers().isEmpty()) {
                            podMap.put("image", pod.getSpec()
                                    .getContainers().get(0).getImage());
                        }

                        pods.add(podMap);
                    });
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return pods;
    }
}