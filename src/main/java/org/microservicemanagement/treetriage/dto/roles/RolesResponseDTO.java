package org.microservicemanagement.treetriage.dto.roles;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;

public record RolesResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @JsonProperty(value = "name") String roleName
) {}
