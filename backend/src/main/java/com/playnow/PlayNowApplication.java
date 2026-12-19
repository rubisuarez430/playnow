package com.playnow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point of the PlayNow back-end.
 * Publishes the REST API under /api and the React front-end under /app.
 */
@SpringBootApplication
@EnableScheduling
public class PlayNowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlayNowApplication.class, args);
    }
}
