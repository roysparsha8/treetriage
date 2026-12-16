package org.microservicemanagement.treetriage.dto.authentication;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;

public record AuthenticationResponseDTO(
        @NotNull @ObfuscateId Long id,
        @NotNull @Email String email
) {}
