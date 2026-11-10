package org.microservicemanagement.treetriage.dto;

import java.time.Instant;

public record TelemetryResponseDTO(String id, Instant timestamp) {}
