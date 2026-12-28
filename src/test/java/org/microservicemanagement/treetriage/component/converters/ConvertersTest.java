package org.microservicemanagement.treetriage.component.converters;

import io.r2dbc.postgresql.codec.Json;
import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.component.obfuscator.IdObfuscator;
import org.springframework.core.MethodParameter;
import org.springframework.core.convert.TypeDescriptor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class ConvertersTest {

    @SuppressWarnings("unused")
    private void sampleMethod(@ObfuscateId Long annotatedId, Long plainId) {}

    @Test
    void jsonNodeConvertersRoundTrip() {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNodeToJsonConverter toJson = new JsonNodeToJsonConverter();
        JsonToJsonNodeConverter toJsonNode = new JsonToJsonNodeConverter(objectMapper);

        JsonNode node = objectMapper.readTree("{\"key\":\"value\",\"count\":3}");
        Json json = toJson.convert(node);
        assertThat(json.asString()).contains("\"key\":\"value\"");

        JsonNode restored = toJsonNode.convert(json);
        assertThat(restored.get("key").asString()).isEqualTo("value");
        assertThat(restored.get("count").asInt()).isEqualTo(3);
    }

    @Test
    void obfuscateIdUrlConverterMatchesAndConverts() throws Exception {
        IdObfuscator obfuscator = new IdObfuscator("23Ma#_ps$,xH", 12);
        ObfuscateIdUrlConverter converter = new ObfuscateIdUrlConverter(obfuscator);

        assertThat(converter.getConvertibleTypes()).hasSize(1);

        Method method = ConvertersTest.class.getDeclaredMethod("sampleMethod", Long.class, Long.class);
        TypeDescriptor stringType = TypeDescriptor.valueOf(String.class);
        TypeDescriptor annotatedTarget = new TypeDescriptor(new MethodParameter(method, 0));
        TypeDescriptor plainTarget = new TypeDescriptor(new MethodParameter(method, 1));

        assertThat(converter.matches(stringType, annotatedTarget)).isTrue();
        assertThat(converter.matches(stringType, plainTarget)).isFalse();

        String encoded = obfuscator.encode(99L);
        assertThat(converter.convert(encoded, stringType, annotatedTarget)).isEqualTo(99L);
        assertThat(converter.convert("invalid-hash", stringType, annotatedTarget)).isNull();
    }
}
