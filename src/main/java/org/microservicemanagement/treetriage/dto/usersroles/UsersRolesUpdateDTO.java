package org.microservicemanagement.treetriage.dto.usersroles;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;

public record UsersRolesUpdateDTO(
        @JsonProperty(value = "user_id") @ObfuscateId Long userId,
        @JsonProperty(value = "role_id") @ObfuscateId Long roleId
) {}
