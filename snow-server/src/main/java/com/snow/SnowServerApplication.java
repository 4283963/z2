package com.snow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SnowServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(SnowServerApplication.class, args);
    }
}