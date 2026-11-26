package org.microservicemanagement.treetriage.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Map;

public enum ClassificationResult {
    HEALTHY("healthy"),
    DATABASE_POOL_EXHAUSTED("database_pool_exhausted"),
    MEMORY_LEAK("memory_leak"),
    NETWORK_REGRESSION("network_regression");

    private final String classificationResult;
    private static final Map<String, ClassificationResult> jsonToClassificationResult = Map.ofEntries(
            Map.entry("healthy", ClassificationResult.HEALTHY),
            Map.entry("database_pool_exhausted", ClassificationResult.DATABASE_POOL_EXHAUSTED),
            Map.entry("memory_leak", ClassificationResult.MEMORY_LEAK),
            Map.entry("network_regression", ClassificationResult.NETWORK_REGRESSION)
    );

    private ClassificationResult(String classificationResult) {
        this.classificationResult = classificationResult;
    }

    @JsonValue
    public String getValue() {
        return classificationResult;
    }

    public static ClassificationResult fromValue(String value) throws IllegalArgumentException {
        if(jsonToClassificationResult.containsKey(value)) {
            return jsonToClassificationResult.get(value);
        } else {
            throw new IllegalArgumentException(value + " not found");
        }
    }

}
