package com.example.demoprj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DemoprjApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoprjApplication.class, args);
    }

}
