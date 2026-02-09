package com.intihalapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableCaching
public class IntihalAppApplication {
    public static void main(String[] args) {
        SpringApplication.run(IntihalAppApplication.class, args);
    }
}
