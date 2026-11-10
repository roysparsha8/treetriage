package org.microservicemanagement.treetriage.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.microservicemanagement.treetriage.enums.Environment;

public record IncidentResultResponseDTO(
        @NotNull @JsonProperty(value = "id") String hashIncidentResultId,
        @NotNull @JsonProperty(value = "name") String serviceName,
        @NotNull @JsonProperty(value = "environment") Environment environment,
        @JsonProperty(value = "result") ClassificationResult classificationResult
) {}
