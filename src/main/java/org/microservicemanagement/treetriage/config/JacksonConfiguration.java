package org.microservicemanagement.treetriage.config;

import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.support.JacksonHandlerInstantiator;


// This configuration is particularly added because Jackson needs to use the serializers ObfuscateIdSerializer and ObfuscateIdDeserializer
// which are made by me and they uses Spring Webflux dependency injection mechanism to brinf the Obfuscator component. Now, Jackson normally
// creates serializers internally by calling default constructor though I need the constructors of those serializers which are written by me
// to run, as they will instantiate the Obfuscator. For this, this conficuration will make jackson to create the serializers using
// Spring Webflux internally jackson serialization mechanism.
@Configuration
public class JacksonConfiguration {
    @Bean
    public JsonMapperBuilderCustomizer jacksonCustomizer(AutowireCapableBeanFactory beanFactory) {
        return jsonMapperBuilder -> jsonMapperBuilder.handlerInstantiator(new JacksonHandlerInstantiator(beanFactory));
    }
}
