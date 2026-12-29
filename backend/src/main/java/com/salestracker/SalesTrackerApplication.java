package com.salestracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Commission-Based Sales Staff Tracker
 * CGB1201 - Java Programming Project
 *
 * Entry point for the Spring Boot backend. Boots the embedded server,
 * wires up the Controller -> Service -> Repository -> MySQL stack,
 * and applies the JWT-based security configuration.
 */
@SpringBootApplication
public class SalesTrackerApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesTrackerApplication.class, args);
    }
}
