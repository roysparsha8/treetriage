package org.microservicemanagement.treetriage.dto.users;

import jakarta.validation.constraints.Email;

public record UsersUpdateDTO(
        @Email String email,
        String password,
        boolean active
) {}
