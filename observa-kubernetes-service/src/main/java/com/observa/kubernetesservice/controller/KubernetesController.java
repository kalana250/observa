package com.observa.kubernetesservice.controller;

import com.observa.kubernetesservice.service.ClusterService;
import com.observa.kubernetesservice.service.DeploymentService;
import com.observa.kubernetesservice.service.PodService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/kubernetes")
public class KubernetesController {

    private final ClusterService clusterService;
    private final PodService podService;
    private final DeploymentService deploymentService;

    public KubernetesController(ClusterService clusterService,
                                PodService podService,
                                DeploymentService deploymentService) {
        this.clusterService = clusterService;
        this.podService = podService;
        this.deploymentService = deploymentService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Kubernetes Service is running!");
    }

    @GetMapping("/cluster/info")
    public ResponseEntity<Map<String, Object>> getClusterInfo() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", clusterService.getClusterInfo());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pods")
    public ResponseEntity<Map<String, Object>> getAllPods() {
        List<Map<String, Object>> pods = podService.getAllPods();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("count", pods.size());
        response.put("data", pods);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/pods/namespace/{namespace}")
    public ResponseEntity<Map<String, Object>> getPodsByNamespace(
            @PathVariable String namespace) {
        List<Map<String, Object>> pods =
                podService.getPodsByNamespace(namespace);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("count", pods.size());
        response.put("data", pods);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/deployments")
    public ResponseEntity<Map<String, Object>> getAllDeployments() {
        List<Map<String, Object>> deployments =
                deploymentService.getAllDeployments();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("count", deployments.size());
        response.put("data", deployments);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/deployments/{namespace}/{name}/scale")
    public ResponseEntity<Map<String, Object>> scaleDeployment(
            @PathVariable String namespace,
            @PathVariable String name,
            @RequestParam int replicas) {
        boolean scaled = deploymentService.scaleDeployment(
                namespace, name, replicas);
        Map<String, Object> response = new HashMap<>();
        response.put("success", scaled);
        response.put("message", scaled
                ? "Deployment scaled to " + replicas
                : "Failed to scale");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/deployments/{namespace}/{name}")
    public ResponseEntity<Map<String, Object>> deleteDeployment(
            @PathVariable String namespace,
            @PathVariable String name) {
        boolean deleted = deploymentService.deleteDeployment(
                namespace, name);
        Map<String, Object> response = new HashMap<>();
        response.put("success", deleted);
        response.put("message", deleted
                ? "Deployment deleted"
                : "Failed to delete");
        return ResponseEntity.ok(response);
    }
}