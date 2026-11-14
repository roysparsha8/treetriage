package org.microservicemanagement.treetriage.dto.roles;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RolesResponseDTO(
        @JsonProperty(value = "id") Long id,
        @JsonProperty(value = "name") String roleName
) {}
