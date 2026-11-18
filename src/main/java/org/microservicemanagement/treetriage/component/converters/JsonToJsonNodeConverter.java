package org.microservicemanagement.treetriage.component.converters;

import io.r2dbc.postgresql.codec.Json;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@ReadingConverter
public class JsonToJsonNodeConverter implements Converter<Json, JsonNode> {
    private final ObjectMapper objectMapper;

    public JsonToJsonNodeConverter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public JsonNode convert(Json source) throws JacksonException {
        return objectMapper.readTree(source.asString());
    }
}
