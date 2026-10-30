package org.microservicemanagement.treetriage.data.batch;

import org.microservicemanagement.treetriage.enums.Environment;

import java.time.Instant;

public record SystemTelemetry(
        Long id,
        Instant createdAt,
        Instant timestamp,
        String serviceId,
        Environment environment,
        Double cpuUtilization,
        Long memoryUsageBytes,
        Double httpServerErrorRate,
        Double averageResponseTimeMs,
        Long dbActiveConnections,
        Long dbConnectionTimeouts,
        Long threadCount
) {}
