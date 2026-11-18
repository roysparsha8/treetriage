package org.microservicemanagement.treetriage.component.serializer;

import org.microservicemanagement.treetriage.component.obfuscator.Obfuscator;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;


public class ObfuscateIdSerializer extends ValueSerializer<Long> {
    private final Obfuscator<Long, String> obfuscator;

    public ObfuscateIdSerializer(Obfuscator<Long, String> obfuscator) {
        this.obfuscator = obfuscator;
    }

    @Override
    public void serialize(Long value, JsonGenerator generator, SerializationContext context) {
        try {
            generator.writeString(obfuscator.encode(value));
        } catch(InvalidIdException ex) {
            context.reportMappingProblem(ex.getMessage());
        }
    }
}