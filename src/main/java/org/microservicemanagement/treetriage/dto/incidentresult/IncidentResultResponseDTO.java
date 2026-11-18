package org.microservicemanagement.treetriage.dto.incidentresult;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.microservicemanagement.treetriage.enums.Environment;

public record IncidentResultResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @JsonProperty(value = "name") String serviceName,
        @JsonProperty(value = "environment") Environment environment,
        @JsonProperty(value = "result") ClassificationResult classificationResult
) {}
