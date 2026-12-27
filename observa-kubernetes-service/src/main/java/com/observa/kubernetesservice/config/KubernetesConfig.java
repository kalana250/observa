package com.observa.kubernetesservice.config;

import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KubernetesConfig {

    @Bean
    public KubernetesClient kubernetesClient() {
        try {
            System.out.println("==========================================");
            System.out.println("Connecting to Kubernetes...");

            Config config = Config.autoConfigure(null);
            KubernetesClient client = new KubernetesClientBuilder()
                    .withConfig(config)
                    .build();

            int nodes = client.nodes().list().getItems().size();

            System.out.println("==========================================");
            System.out.println("Connected to Kubernetes!");
            System.out.println("Master URL: " + client.getMasterUrl());
            System.out.println("Nodes: " + nodes);
            System.out.println("==========================================");

            return client;
        } catch (Exception e) {
            System.out.println("==========================================");
            System.out.println("K8s connection failed: " + e.getMessage());
            System.out.println("==========================================");
            return new KubernetesClientBuilder().build();
        }
    }
}