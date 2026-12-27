package com.observa.metricsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ObservaMetricsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                ObservaMetricsServiceApplication.class, args);
    }
}