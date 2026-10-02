package org.microservicemanagement.treetriage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class ObjectMapperCreator {
    @Bean
    public ObjectMapper getObjectMapper() {
        return new ObjectMapper();
    }
}
