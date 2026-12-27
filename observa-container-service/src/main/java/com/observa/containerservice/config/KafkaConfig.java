package com.observa.containerservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String CONTAINER_EVENTS_TOPIC =
            "observa-container-events";

    @Bean
    public NewTopic containerEventsTopic() {
        return TopicBuilder.name(CONTAINER_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}