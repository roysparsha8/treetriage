package org.microservicemanagement.treetriage.utils;

import lombok.NoArgsConstructor;
import org.microservicemanagement.treetriage.enums.Environment;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
@NoArgsConstructor
public class EnvironmentToStringConverter implements Converter<Environment, String> {
    @Override
    public String convert(Environment environment) {
        return environment.getValue();
    }
}
