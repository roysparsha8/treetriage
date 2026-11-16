package org.microservicemanagement.treetriage.dto.systemtelemetry;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

//"metrics": {
//  "cpu_utilization": 88.4,
//  "memory_usage_bytes": 4294967296,
//  "http_error_rate_5xx": 6.2,
//  "average_response_time_ms": 450.0,
//  "db_active_connections": 98,
//  "db_connection_timeouts": 14,
//  "thread_count": 342
//}

public record SystemMetricsPayloadDTO(
        @NotNull @JsonProperty(value = "cpu_utilization") Double cpuUtilization,
        @NotNull @JsonProperty(value = "memory_usage_bytes") Long memoryUsageBytes,
        @NotNull @JsonProperty(value = "http_error_rate_5xx") Double httpServerErrorRate,
        @NotNull @JsonProperty(value = "average_response_time_ms") Double averageResponseTimeMs,
        @NotNull @JsonProperty(value = "db_active_connections") Long dbActiveConnections,
        @NotNull @JsonProperty(value = "db_connection_timeouts") Long dbConnectionTimeouts,
        @NotNull @JsonProperty(value = "thread_count") Long threadCount
) {}
