package com.observa.authservice;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ObservaAuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ObservaAuthServiceApplication.class, args);
    }
}