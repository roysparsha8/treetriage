package org.microservicemanagement.treetriage.dto.treetriagemodels;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TreetriageModelsUpdateDTO(
        @JsonProperty(value = "name") String modelName,
        @JsonProperty(value = "url") String modelUrl
) {}
