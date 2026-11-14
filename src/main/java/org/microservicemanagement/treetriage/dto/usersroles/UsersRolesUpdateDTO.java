package org.microservicemanagement.treetriage.dto.usersroles;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UsersRolesUpdateDTO(
        @JsonProperty(value = "user_id") Long userId,
        @JsonProperty(value = "role_id") Long roleId
) {}
