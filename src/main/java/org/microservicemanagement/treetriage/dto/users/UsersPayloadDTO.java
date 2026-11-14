package org.microservicemanagement.treetriage.dto.users;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record UsersPayloadDTO(
        @NotNull @Email @JsonProperty(value = "email") String email,
        @NotNull @JsonProperty(value = "password") String password,
        @NotNull @JsonProperty(value = "active") boolean active
) {}
