package com.stommarket24;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@org.springframework.cache.annotation.EnableCaching
public class Stommarket24Application {
    public static void main(String[] args) {
        // Lets Hibernate's Byte Buddy run on JDKs newer than it officially knows (e.g. JDK 27).
        // Our bytecode targets Java 21, so this only affects proxy generation at runtime.
        System.setProperty("net.bytebuddy.experimental", "true");
        SpringApplication.run(Stommarket24Application.class, args);
    }
}
