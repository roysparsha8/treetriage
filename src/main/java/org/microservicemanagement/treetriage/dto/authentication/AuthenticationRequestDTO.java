package org.microservicemanagement.treetriage.dto.authentication;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record AuthenticationRequestDTO(
        @NotNull @Email @JsonProperty(value = "email") String email,
        @NotNull @JsonProperty(value = "password") String password
) {}
