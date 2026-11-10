package org.microservicemanagement.treetriage.utils;

import lombok.NoArgsConstructor;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

@WritingConverter
@NoArgsConstructor
public class ClassificationResultToStringConverter implements Converter<ClassificationResult, String> {
    @Override
    public String convert(ClassificationResult classificationResult) {
        return classificationResult.getValue();
    }
}
