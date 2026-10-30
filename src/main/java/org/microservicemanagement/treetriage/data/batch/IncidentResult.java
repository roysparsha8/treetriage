package org.microservicemanagement.treetriage.data.batch;

import org.microservicemanagement.treetriage.enums.ClassificationResult;

import java.time.Instant;

public record IncidentResult(
        Long id,
        Instant createdAt,
        Instant timestamp,
        Long systemTelemetryId,
        Long decisionTreeId,
        ClassificationResult classificationResult
) {}
