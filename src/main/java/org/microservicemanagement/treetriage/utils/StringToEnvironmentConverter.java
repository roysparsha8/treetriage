package org.microservicemanagement.treetriage.utils;

import lombok.NoArgsConstructor;
import org.microservicemanagement.treetriage.enums.Environment;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
@NoArgsConstructor
public class StringToEnvironmentConverter implements Converter<String, Environment> {
    @Override
    public Environment convert(String environment) throws IllegalArgumentException {
        return Environment.fromValue(environment);
    }
}
