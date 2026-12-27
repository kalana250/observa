package com.observa.cicdservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String CICD_EVENTS_TOPIC =
            "observa-cicd-events";
    public static final String ALERTS_TOPIC = "observa-alerts";

    @Bean
    public NewTopic cicdEventsTopic() {
        return TopicBuilder.name(CICD_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}