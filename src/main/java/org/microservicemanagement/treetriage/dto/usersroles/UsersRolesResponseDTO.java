package org.microservicemanagement.treetriage.dto.usersroles;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.ResponseDTO;

public record UsersRolesResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @JsonProperty(value = "user_id") @ObfuscateId Long userId,
        @JsonProperty(value = "role_id") @ObfuscateId Long roleId
) implements ResponseDTO {}
