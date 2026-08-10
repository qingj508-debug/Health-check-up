package com.qinlin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HealthJobsApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthJobsApplication.class, args);
    }

}
