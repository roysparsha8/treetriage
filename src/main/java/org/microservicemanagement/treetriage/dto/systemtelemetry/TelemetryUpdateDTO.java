package org.microservicemanagement.treetriage.dto.systemtelemetry;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.enums.Environment;

import java.time.Instant;

public record TelemetryUpdateDTO(
        @JsonProperty(value = "timestamp") Instant timestamp,
        @JsonProperty(value = "service_id") String serviceId,
        @JsonProperty(value = "environment") Environment environment,
        @JsonProperty(value = "metrics") SystemMetricsUpdateDTO metrics
) {}
