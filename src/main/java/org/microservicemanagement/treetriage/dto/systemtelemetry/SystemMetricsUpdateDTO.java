package org.microservicemanagement.treetriage.dto.systemtelemetry;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SystemMetricsUpdateDTO(
        @JsonProperty(value = "cpu_utilization") Double cpuUtilization,
        @JsonProperty(value = "memory_usage_bytes") Long memoryUsageBytes,
        @JsonProperty(value = "http_error_rate_5xx") Double httpServerErrorRate,
        @JsonProperty(value = "average_response_time_ms") Double averageResponseTimeMs,
        @JsonProperty(value = "db_active_connections") Long dbActiveConnections,
        @JsonProperty(value = "db_connection_timeouts") Long dbConnectionTimeouts,
        @JsonProperty(value = "thread_count") Long threadCount
) {}
