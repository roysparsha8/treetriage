package org.microservicemanagement.treetriage.dto.treetriagemodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record TreetriageModelsPayloadDTO(
        @NotNull @JsonProperty(value = "name") String modelName,
        @NotNull @JsonProperty(value = "url") String modelUrl
) {}
