package org.microservicemanagement.treetriage.config;

import ch.qos.logback.classic.pattern.ClassNameOnlyAbbreviator;
import org.microservicemanagement.treetriage.component.converters.ObfuscateIdUrlConverter;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;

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
