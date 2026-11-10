package org.microservicemanagement.treetriage.model;

import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.microservicemanagement.treetriage.enums.Environment;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@NoArgsConstructor
@Table(value = "system_telemetry")
public class SystemTelemetry {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    @Setter(value = AccessLevel.PRIVATE)
    private Instant createdAt;

    private Instant timestamp;
    private String serviceId;
    private Environment environment;
    private Double cpuUtilization;
    private Long memoryUsageBytes;
    private Double httpServerErrorRate;
    private Double averageResponseTimeMs;
    private Long dbActiveConnections;
    private Long dbConnectionTimeouts;
    private Long threadCount;

    public SystemTelemetry(Instant timestamp, String serviceId, Environment environment, Double cpuUtilization, Long memoryUsageBytes, Double httpServerErrorRate, Double averageResponseTimeMs, Long dbActiveConnections, Long dbConnectionTimeouts, Long threadCount) {
        this.timestamp = timestamp;
        this.serviceId = serviceId;
        this.environment = environment;
        this.cpuUtilization = cpuUtilization;
        this.memoryUsageBytes = memoryUsageBytes;
        this.httpServerErrorRate = httpServerErrorRate;
        this.averageResponseTimeMs = averageResponseTimeMs;
        this.dbActiveConnections = dbActiveConnections;
        this.dbConnectionTimeouts = dbConnectionTimeouts;
        this.threadCount = threadCount;
    }
}
