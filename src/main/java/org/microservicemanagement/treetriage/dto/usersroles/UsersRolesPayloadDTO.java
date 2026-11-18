package org.microservicemanagement.treetriage.dto.usersroles;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;

public record UsersRolesPayloadDTO(
        @NotNull @JsonProperty(value = "user_id") @ObfuscateId Long userId,
        @NotNull @JsonProperty(value = "role_id") @ObfuscateId Long roleId
) {}
