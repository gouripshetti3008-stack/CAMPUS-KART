package com.campuskart.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final Path uploadDir;

    public WebMvcConfig(@Value("${campuskart.upload.dir:uploads/products}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path root = Paths.get("").toAbsolutePath().normalize();
        String rootUri = root.toUri().toString();

        registry.addResourceHandler("/index.html", "/styles.css", "/app.js")
            .addResourceLocations(rootUri);

        registry.addResourceHandler("/css/**")
            .addResourceLocations(root.resolve("css").toUri().toString());

        registry.addResourceHandler("/js/**")
            .addResourceLocations(root.resolve("js").toUri().toString());

        registry.addResourceHandler("/images/**")
            .addResourceLocations(root.resolve("images").toUri().toString());

        registry.addResourceHandler("/assets/**")
            .addResourceLocations(root.resolve("assets").toUri().toString());

        registry.addResourceHandler("/pages/**")
            .addResourceLocations(root.resolve("pages").toUri().toString());

        registry.addResourceHandler("/uploads/products/**")
            .addResourceLocations(uploadDir.toUri().toString());
    }
}
