package com.example.photoworkflow;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // This tells Spring that "localhost:8080/images/..."
        // actually refers to your D: drive folder
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:///D:/Pictures/Sony/Photo Contest/");
    }
}