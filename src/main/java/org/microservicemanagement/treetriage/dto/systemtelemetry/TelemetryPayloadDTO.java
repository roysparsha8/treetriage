package org.microservicemanagement.treetriage.dto.systemtelemetry;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.enums.Environment;

import java.time.Instant;

public record TelemetryPayloadDTO(
        @NotNull @JsonProperty(value = "timestamp") Instant timestamp,
        @NotNull @JsonProperty(value = "service_id") String serviceId,
        @NotNull @JsonProperty(value = "environment") Environment environment,
        @NotNull @JsonProperty(value = "metrics") SystemMetricsPayloadDTO metrics
) {}
