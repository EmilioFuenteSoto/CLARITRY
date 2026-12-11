package com.emi.claritry.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.emi.claritry.services.ImagenService;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path carpeta = Paths.get(ImagenService.CARPETA).toAbsolutePath().normalize();
        try {
            Files.createDirectories(carpeta);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        String ubicacion = "file:" + carpeta.toString().replace("\\", "/") + "/";
        System.out.println(">>> Sirviendo imágenes desde: " + ubicacion);

        registry.addResourceHandler("/uploads/**").addResourceLocations(ubicacion);
    }
}