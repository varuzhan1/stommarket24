package com.stommarket24;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class Stommarket24Application {
    public static void main(String[] args) {
        SpringApplication.run(Stommarket24Application.class, args);
    }
}
