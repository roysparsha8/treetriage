package org.microservicemanagement.treetriage.dto.systemtelemetry;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.ResponseDTO;
import org.microservicemanagement.treetriage.enums.Environment;

import java.time.Instant;

public record TelemetryResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @JsonProperty(value = "timestamp") Instant timestamp,
        @JsonProperty(value = "service_id") String serviceId,
        @JsonProperty(value = "environment") Environment environment,
        @JsonProperty(value = "metrics") SystemMetricsDTO metrics
) implements ResponseDTO {}
