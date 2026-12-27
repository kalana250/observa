package com.observa.metricsservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String METRICS_TOPIC = "observa-metrics";
    public static final String ALERTS_TOPIC = "observa-alerts";

    @Bean
    public NewTopic metricsTopic() {
        return TopicBuilder.name(METRICS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic alertsTopic() {
        return TopicBuilder.name(ALERTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}