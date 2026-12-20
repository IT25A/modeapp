package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Einstiegspunkt der Spring-Boot-Anwendung.
 * Startet das Backend und initialisiert die Spring-Konfiguration.
 */
@SpringBootApplication
public class BackendApplication {

    /**
     * Startet die Spring-Boot-Anwendung.
     *
     * @param args Kommandozeilenargumente beim Programmstart
     */
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}