package org.microservicemanagement.treetriage.dto.incidentresult;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.enums.ClassificationResult;

import java.time.Instant;

public record IncidentResultUpdateDTO(
        @JsonProperty(value = "timestamp") Instant timestamp,
        @JsonProperty(value = "telemetry_id") Long systemTelemetryId,
        @JsonProperty(value = "decision_tree_id") Long decisionTreeId,
        @JsonProperty(value = "result") ClassificationResult classificationResult
) {}
