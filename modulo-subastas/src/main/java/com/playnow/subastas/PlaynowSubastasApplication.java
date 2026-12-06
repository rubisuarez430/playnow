package com.playnow.subastas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Clase principal del modulo de productos y subastas de PlayNow.
 * Arranca el servidor en http://localhost:8082
 */
@SpringBootApplication
@EnableScheduling
public class PlaynowSubastasApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlaynowSubastasApplication.class, args);
    }
}
