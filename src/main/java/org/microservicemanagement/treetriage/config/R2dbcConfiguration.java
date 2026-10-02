package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.utils.JsonNodeToJsonConverter;
import org.microservicemanagement.treetriage.utils.JsonToJsonNodeConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.R2dbcDialect;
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

    // r2dbcDialect will be provided by Spring
    @Bean
    public R2dbcCustomConversions getR2dbcCustomConversions(R2dbcDialect r2dbcDialect) {
        return R2dbcCustomConversions.of(r2dbcDialect, List.of(new JsonNodeToJsonConverter(), new JsonToJsonNodeConverter(objectMapper)));
    }
}
