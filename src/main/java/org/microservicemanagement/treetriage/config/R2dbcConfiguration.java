package org.microservicemanagement.treetriage.config;

import io.r2dbc.spi.ConnectionFactory;
import org.microservicemanagement.treetriage.utils.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.DialectResolver;
import tools.jackson.databind.ObjectMapper;
import java.util.List;

// This is a configuration for converting JsonNode object to Json object and Json object back to JsonNode. This is because
// we need JsonNode to manipulate some data

@Configuration
public class R2dbcConfiguration {
    private final ObjectMapper objectMapper;

    // objectMapper is created by ObjectMapperCreator configuration bean and will be injected by Spring
    public R2dbcConfiguration(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // connectionFactory will be provided by Spring
    @Bean(value = "getR2dbcCustomConversions")
    public R2dbcCustomConversions getR2dbcCustomConversions(ConnectionFactory connectionFactory) {
        return R2dbcCustomConversions.of(
                DialectResolver.getDialect(connectionFactory),
                List.of(
                        new JsonNodeToJsonConverter(),
                        new JsonToJsonNodeConverter(objectMapper),
                        new ClassificationResultToStringConverter(),
                        new StringToClassificationResultConverter(),
                        new EnvironmentToStringConverter(),
                        new StringToEnvironmentConverter()
                )
        );
    }
}

