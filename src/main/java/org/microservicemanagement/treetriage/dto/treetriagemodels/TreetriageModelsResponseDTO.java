package org.microservicemanagement.treetriage.dto.treetriagemodels;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TreetriageModelsResponseDTO(
        @JsonProperty(value = "id") Long id,
        @JsonProperty(value = "name") String modelName
) {}
