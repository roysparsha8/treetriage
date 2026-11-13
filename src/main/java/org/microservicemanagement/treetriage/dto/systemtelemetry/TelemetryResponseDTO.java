package org.microservicemanagement.treetriage.dto.systemtelemetry;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record TelemetryResponseDTO(
        @JsonProperty(value = "id") Long id,
        @JsonProperty(value = "timestamp") Instant timestamp
) {}
