package org.microservicemanagement.treetriage.component.serializer;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.component.obfuscator.IdObfuscator;
import org.microservicemanagement.treetriage.component.obfuscator.Obfuscator;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ObfuscateIdSerializerDeserializerTest {

    @Test
    void serializerWritesEncodedIdAndReportsProblemOnError() throws Exception {
        IdObfuscator obfuscator = new IdObfuscator("23Ma#_ps$,xH", 12);
        ObfuscateIdSerializer serializer = new ObfuscateIdSerializer(obfuscator);

        JsonGenerator generator = mock(JsonGenerator.class);
        SerializationContext context = mock(SerializationContext.class);

        serializer.serialize(15L, generator, context);
        verify(generator).writeString(obfuscator.encode(15L));

        @SuppressWarnings("unchecked")
        Obfuscator<Long, String> failingObfuscator = mock(Obfuscator.class);
        when(failingObfuscator.encode(null)).thenThrow(new InvalidIdException("Id is not valid"));
        ObfuscateIdSerializer failingSerializer = new ObfuscateIdSerializer(failingObfuscator);

        failingSerializer.serialize(null, generator, context);
        verify(context).reportMappingProblem("Id is not valid");
    }

    @Test
    void deserializerDecodesIdAndHandlesInvalidHash() throws Exception {
        IdObfuscator obfuscator = new IdObfuscator("23Ma#_ps$,xH", 12);
        ObfuscateIdDeserializer deserializer = new ObfuscateIdDeserializer(obfuscator);

        JsonParser parser = mock(JsonParser.class);
        DeserializationContext context = mock(DeserializationContext.class);

        String encoded = obfuscator.encode(77L);
        when(parser.getValueAsString()).thenReturn(encoded);
        assertThat(deserializer.deserialize(parser, context)).isEqualTo(77L);

        when(parser.getValueAsString()).thenReturn("bad-hash");
        when(context.handleWeirdStringValue(Long.class, "bad-hash", "Input id is not valid")).thenReturn(null);
        assertThat(deserializer.deserialize(parser, context)).isNull();
        verify(context).handleWeirdStringValue(Long.class, "bad-hash", "Input id is not valid");
    }
}
