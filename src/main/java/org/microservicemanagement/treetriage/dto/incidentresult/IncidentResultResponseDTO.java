package org.microservicemanagement.treetriage.dto.incidentresult;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.ResponseDTO;
import org.microservicemanagement.treetriage.enums.Environment;

public record IncidentResultResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @JsonProperty(value = "name") String serviceName,
        @JsonProperty(value = "environment") Environment environment,
        @JsonProperty(value = "result") String classificationResult
) implements ResponseDTO {}
