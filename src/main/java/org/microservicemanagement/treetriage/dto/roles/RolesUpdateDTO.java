package org.microservicemanagement.treetriage.dto.roles;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RolesUpdateDTO(@JsonProperty(value = "name") String roleName) {}
