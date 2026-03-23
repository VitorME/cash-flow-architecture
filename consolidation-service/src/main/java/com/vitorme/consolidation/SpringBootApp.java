package com.vitorme.consolidation;

import static org.springframework.boot.SpringApplication.run;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableCaching
@EnableScheduling
@SpringBootApplication
public class SpringBootApp {

    public static final long STARTUP_TIMESTAMP = System.currentTimeMillis();

    public static void main(String[] args) {
        run(SpringBootApp.class, args);
    }

}
