package org.microservicemanagement.treetriage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@Configuration
public class ModelConfiguration {
    @Bean(value = "onnxSystemTelemetryToIncidentResultModel")
    public Resource getOnnxSystemTelemetryToIncidentResultModel() {
        return new ClassPathResource("models/MODEL_1.onnx");
    }
}
