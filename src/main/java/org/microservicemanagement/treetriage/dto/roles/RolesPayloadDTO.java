package org.microservicemanagement.treetriage.dto.roles;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record RolesPayloadDTO(@NotNull @JsonProperty(value = "name") String roleName) {}
