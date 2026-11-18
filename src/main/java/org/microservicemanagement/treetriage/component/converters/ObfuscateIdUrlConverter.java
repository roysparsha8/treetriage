package org.microservicemanagement.treetriage.component.converters;

import org.jspecify.annotations.NonNull;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.component.obfuscator.Obfuscator;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;
import org.springframework.core.convert.TypeDescriptor;
import org.springframework.core.convert.converter.ConditionalGenericConverter;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class ObfuscateIdUrlConverter implements ConditionalGenericConverter {
    private final Obfuscator<Long, String> obfuscator;

    public ObfuscateIdUrlConverter(Obfuscator<Long, String> obfuscator) {
        this.obfuscator = obfuscator;
    }

    @Override
    public Set<ConvertiblePair> getConvertibleTypes() {
        return Set.of(new ConvertiblePair(String.class, Long.class));
    }

    @Override
    public boolean matches(@NonNull TypeDescriptor sourceType, @NonNull TypeDescriptor targetType) {
        return targetType.hasAnnotation(ObfuscateId.class);
    }

    @Override
    public Object convert(Object source, @NonNull TypeDescriptor sourceType, @NonNull TypeDescriptor targetType) {
        try {
            return obfuscator.decode((String)source);
        } catch(InvalidIdHashException e) {
            return null;
        }
    }
}
