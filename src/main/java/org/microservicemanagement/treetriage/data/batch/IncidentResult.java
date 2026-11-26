package org.microservicemanagement.treetriage.data.batch;

import java.time.Instant;

public record IncidentResult(
        Long id,
        Instant createdAt,
        Instant timestamp,
        Long systemTelemetryId,
        Long decisionTreeId,
        String classificationResult
) {}
