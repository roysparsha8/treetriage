package org.microservicemanagement.treetriage.enums;

import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;

public enum Environment {
    PRODUCTION("production"),
    DEVELOPMENT("development"),
    STAGING("staging");

    private final String env;
    private static final Map<String, Environment> jsonToEnvironmentMap = Map.ofEntries(
            Map.entry("production", Environment.PRODUCTION),
            Map.entry("development", Environment.DEVELOPMENT),
            Map.entry("staging", Environment.STAGING)
    );

    private Environment(String env) {
        this.env = env;
    }

    @JsonValue
    public String getValue() {
        return env;
    }

    public static Environment fromValue(String value) throws IllegalArgumentException {
        if(jsonToEnvironmentMap.containsKey(value)) {
            return jsonToEnvironmentMap.get(value);
        } else {
            throw new IllegalArgumentException(value + " not found");
        }
    }
}
