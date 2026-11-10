package org.microservicemanagement.treetriage.utils;

import lombok.NoArgsConstructor;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

@ReadingConverter
@NoArgsConstructor
public class StringToClassificationResultConverter implements Converter<String, ClassificationResult> {
    @Override
    public ClassificationResult convert(String result) throws IllegalArgumentException {
        return ClassificationResult.fromValue(result);
    }
}
