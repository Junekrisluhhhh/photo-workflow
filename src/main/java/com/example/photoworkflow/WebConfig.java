package com.example.photoworkflow;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Exposes the local uploads/ directory so uploaded images can be served at
 * /uploads/** without going through PhotoController.
 *
 * The Spring Security config explicitly permits /uploads/** for anonymous users
 * so the browser can load gallery images without authentication.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}
