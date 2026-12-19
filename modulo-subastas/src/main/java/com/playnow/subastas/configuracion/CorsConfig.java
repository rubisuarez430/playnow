package com.playnow.subastas.configuracion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Permite que el front-end en React (otro dominio o puerto) consuma la API.
 * Los origenes permitidos se leen de la propiedad playnow.cors.origenes.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final String[] origenesPermitidos;

    public CorsConfig(@Value("${playnow.cors.origenes}") String origenes) {
        // Si un origen llega sin protocolo (por ejemplo playnow-web.onrender.com) se le agrega https://
        this.origenesPermitidos = java.util.Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .map(o -> o.startsWith("http") ? o : "https://" + o)
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        registro.addMapping("/api/**")
                .allowedOriginPatterns(origenesPermitidos)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
