package com.scm.smartcontactmanagementsystem.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve profile images
        registry.addResourceHandler("/contactImages/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/contactImages/");

        // Serve certificates/documents
        registry.addResourceHandler("/contactDocuments/**")
                .addResourceLocations("file:" + System.getProperty("user.dir") + "/uploads/contactDocuments/");
    }
}
