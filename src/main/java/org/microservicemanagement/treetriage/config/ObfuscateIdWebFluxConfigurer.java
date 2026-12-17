package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.component.converters.ObfuscateIdUrlConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@Configuration
public class ObfuscateIdWebFluxConfigurer implements WebFluxConfigurer {
    private final ObfuscateIdUrlConverter converter;

    public ObfuscateIdWebFluxConfigurer(ObfuscateIdUrlConverter converter) {
        this.converter = converter;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(converter);
    }
}
