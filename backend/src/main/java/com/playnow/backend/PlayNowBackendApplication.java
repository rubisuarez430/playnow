package com.playnow.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal: arranca el servidor y publica el servicio web
 * de PlayNow en http://localhost:8080. Por ahora incluye el
 * servicio web de registro e inicio de sesión (GA7-220501096-AA5-EV01).
 */
@SpringBootApplication
public class PlayNowBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlayNowBackendApplication.class, args);
    }
}
