package org.microservicemanagement.treetriage.dto.incidentresult;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.enums.ClassificationResult;

import java.time.Instant;

public record IncidentResultPayloadDTO(
        @NotNull @JsonProperty(value = "timestamp") Instant timestamp,
        @NotNull @JsonProperty(value = "telemetry_id") Long systemTelemetryId,
        @NotNull @JsonProperty(value = "decision_tree_id") Long decisionTreeId,
        @NotNull @JsonProperty(value = "result") ClassificationResult classificationResult
) {}
