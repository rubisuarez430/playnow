package com.playnow.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Serves the React build (packaged in static/app) under /app/.
 * Any path that is not a file (e.g. /app/auctions/3) returns index.html,
 * so React Router can render the matching screen. The root /app/ is
 * forwarded to index.html explicitly, because Spring does not pass an
 * empty resource path to the resolver.
 */
@Configuration
public class FrontendConfig implements WebMvcConfigurer {

    private static final String APP_LOCATION = "classpath:/static/app/";
    private static final String APP_INDEX = "static/app/index.html";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/app/**")
                .addResourceLocations(APP_LOCATION)
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String path, Resource location) throws IOException {
                        if (!path.isEmpty()) {
                            Resource file = location.createRelative(path);
                            if (file.exists() && file.isReadable()) {
                                return file;
                            }
                        }
                        Resource index = new ClassPathResource(APP_INDEX);
                        return index.exists() ? index : null;
                    }
                });
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/app/");
        registry.addRedirectViewController("/app", "/app/");
        registry.addViewController("/app/").setViewName("forward:/app/index.html");
        // Interactive API documentation (Swagger UI)
        registry.addRedirectViewController("/docs", "/docs/");
        registry.addViewController("/docs/").setViewName("forward:/docs/index.html");
    }
}
