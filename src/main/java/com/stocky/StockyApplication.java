package com.stocky;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StockyApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockyApplication.class, args);
    }
}