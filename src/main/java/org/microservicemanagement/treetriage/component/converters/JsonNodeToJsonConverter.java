package org.microservicemanagement.treetriage.component.converters;

import io.r2dbc.postgresql.codec.Json;
import lombok.NoArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import tools.jackson.databind.JsonNode;

@WritingConverter
@NoArgsConstructor
public class JsonNodeToJsonConverter implements Converter<JsonNode, Json> {
    @Override
    public Json convert(JsonNode source) {
        return Json.of(source.toString());
    }
}
