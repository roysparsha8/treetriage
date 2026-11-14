package org.microservicemanagement.treetriage.dto.usersroles;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record UsersRolesPayloadDTO(
        @NotNull @JsonProperty(value = "user_id") Long userId,
        @NotNull @JsonProperty(value = "role_id") Long roleId
) {}
