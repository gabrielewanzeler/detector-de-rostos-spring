package com.gabriele.object_detection_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class OpenCVConfig {

    @Value("${opencv.dll.path}")
    private String dllPath;

    @PostConstruct
    public void loadOpenCV() {
        System.load(dllPath);
    }
}