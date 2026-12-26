package com.etoak.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@ConfigurationProperties(prefix = "image")
@Component
public class ImageProperties {

    private String uploadDir;

    private String prefix;

    private List<String> typeList;
}
