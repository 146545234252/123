package com.etoak.config;

import com.etoak.properties.FileProperties;
import com.etoak.properties.ImageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class EtConfig implements WebMvcConfigurer {

    @Autowired
    ImageProperties imageProperties;

    @Autowired
    FileProperties fileProperties;


    /**
     * <mvc:resources mapping="/pics/**" location="file:d:/upload/et2407/" />
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // mapping=/pics/**
        String mapping = imageProperties.getPrefix().endsWith("/") ?
                imageProperties.getPrefix() + "**" : imageProperties.getPrefix() + "/**";

        String location = imageProperties.getUploadDir().endsWith("/") ?
                "file:" + imageProperties.getUploadDir() :
                "file:" + imageProperties.getUploadDir()  + "/";

        String fileMapping = fileProperties.getPrefix().endsWith("/") ?
                fileProperties.getPrefix() + "**" : fileProperties.getPrefix() + "/**";

        String fileLocation = fileProperties.getUploadDir().endsWith("/") ?
                "file:" + fileProperties.getUploadDir() :
                "file:" + fileProperties.getUploadDir()  + "/";

        registry.addResourceHandler(mapping).addResourceLocations(location);
        registry.addResourceHandler(fileMapping).addResourceLocations(fileLocation);
    }

}
