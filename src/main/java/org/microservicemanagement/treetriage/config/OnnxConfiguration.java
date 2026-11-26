package org.microservicemanagement.treetriage.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;

import org.microservicemanagement.treetriage.exception.runtimeexception.OnnxRuntimeConfigurationException;
import org.microservicemanagement.treetriage.exception.runtimeexception.ResourceReadException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.Resource;

import java.io.IOException;

@Configuration
public class OnnxConfiguration {
    private final Logger logger;

    public OnnxConfiguration() {
        logger = LoggerFactory.getLogger(OnnxConfiguration.class);
        logger.info("Instantiating OnnxConfiguration class");
    }

    @Lazy
    @Bean
    public OrtEnvironment getOrtEnvironment() {
        return OrtEnvironment.getEnvironment();
    }

    @Lazy
    @Bean(destroyMethod = "close")
    public OrtSession getOrtSession(@Qualifier(value = "onnxSystemTelemetryToIncidentResultModel") Resource resource, OrtEnvironment ortEnvironment) throws ResourceReadException, OnnxRuntimeConfigurationException {
        try {
            byte[] modelData = resource.getContentAsByteArray();
            OrtSession ortSession = ortEnvironment.createSession(modelData);
            logger.info("Input info from OnnxConfiguration: {}", ortSession.getInputInfo());
            logger.info("Input names from OnnxConfiguration: {}", ortSession.getInputNames());
            logger.info("Output info from OnnxConfiguration: {}", ortSession.getOutputInfo());
            logger.info("Output names from OrtConfiguration: {}", ortSession.getOutputNames());
            return ortSession;
        } catch(IOException ex) {
            throw new ResourceReadException("Error in reading models/MODEL_1.onnx", ex);
        } catch(OrtException ex) {
            throw new OnnxRuntimeConfigurationException("Error in initiating onnx runtime session or using it", ex);
        }
    }
}
