package org.microservicemanagement.treetriage.component.serializer;

import org.microservicemanagement.treetriage.component.obfuscator.Obfuscator;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class ObfuscateIdDeserializer extends ValueDeserializer<Long> {
    private final Obfuscator<Long, String> obfuscator;

    public ObfuscateIdDeserializer(Obfuscator<Long, String> obfuscator) {
        this.obfuscator = obfuscator;
    }

    @Override
    public Long deserialize(JsonParser parser, DeserializationContext context) {
        String encodedId = parser.getValueAsString();
        try {
            return obfuscator.decode(encodedId);
        } catch(InvalidIdHashException ex) {
            return (Long)context.handleWeirdStringValue(Long.class, encodedId, ex.getMessage());
        }
    }
}
