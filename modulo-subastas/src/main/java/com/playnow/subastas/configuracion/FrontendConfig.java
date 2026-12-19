package com.playnow.subastas.configuracion;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Publica el front-end en React (compilado en static/app) en la ruta /app/.
 * Si la ruta no es un archivo (por ejemplo /app/subasta/3), se responde con
 * index.html para que React Router muestre la pantalla correspondiente.
 */
@Configuration
public class FrontendConfig implements WebMvcConfigurer {

    private static final String CARPETA_APP = "classpath:/static/app/";
    private static final String INDICE_APP = "static/app/index.html";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registro) {
        registro.addResourceHandler("/app/**")
                .addResourceLocations(CARPETA_APP)
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String ruta, Resource ubicacion) throws IOException {
                        if (!ruta.isEmpty()) {
                            Resource archivo = ubicacion.createRelative(ruta);
                            if (archivo.exists() && archivo.isReadable()) {
                                return archivo;
                            }
                        }
                        Resource indice = new ClassPathResource(INDICE_APP);
                        return indice.exists() ? indice : null;
                    }
                });
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registro) {
        registro.addRedirectViewController("/app", "/app/");
    }
}
