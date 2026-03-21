package com.vitorme.rename;

import static org.springframework.boot.SpringApplication.run;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SpringBootApp {

    public static final long STARTUP_TIMESTAMP = System.currentTimeMillis();

    public static void main(String[] args) {
        run(SpringBootApp.class, args);
    }

}
