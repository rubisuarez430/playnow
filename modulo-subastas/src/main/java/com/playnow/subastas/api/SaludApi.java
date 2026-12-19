package com.playnow.subastas.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Servicio de verificacion: indica que la API esta en linea (lo usa el servidor en la nube).
 */
@RestController
public class SaludApi {

    /** GET /api/salud - responde el estado de la API. */
    @GetMapping("/api/salud")
    public Map<String, Object> salud() {
        return Map.of("estado", "en linea", "aplicacion", "PlayNow API", "fecha", LocalDateTime.now().toString());
    }
}
