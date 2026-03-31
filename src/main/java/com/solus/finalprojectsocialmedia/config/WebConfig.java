package com.solus.finalprojectsocialmedia.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value(value = "${app.upload.dir}")
    private String userImage;

    @Value(value = ("${app.postMedia.dir}"))
    private String postMedia;


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/user-image/**")
                .addResourceLocations("file:" + userImage + "/");

        registry.addResourceHandler("/post-media/**")
                .addResourceLocations("file:" + postMedia + "/" + "used" + "/");

    }




}

