package org.microservicemanagement.treetriage.dto.treetriagemodels;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.ResponseDTO;

public record TreetriageModelsResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @JsonProperty(value = "name") String modelName
) implements ResponseDTO {}
