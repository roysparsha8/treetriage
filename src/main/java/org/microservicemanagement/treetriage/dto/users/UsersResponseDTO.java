package org.microservicemanagement.treetriage.dto.users;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;

public record UsersResponseDTO(
        @JsonProperty(value = "id") @ObfuscateId Long id,
        @Email @JsonProperty(value = "email") String email,
        @JsonProperty(value = "active") Boolean active
) {}
