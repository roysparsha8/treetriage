package org.microservicemanagement.treetriage.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

//"metrics": {
//  "cpu_utilization": 88.4,
//  "memory_usage_bytes": 4294967296,
//  "http_error_rate_5xx": 6.2,
//  "average_response_time_ms": 450.0,
//  "db_active_connections": 98,
//  "db_connection_timeouts": 14,
//  "thread_count": 342
//}

public record SystemMetricsDTO(
        @JsonProperty(value="cpu_utilization") Double cpuUtilization,
        @JsonProperty(value="memory_usage_bytes") Long memoryUsageBytes,
        @JsonProperty(value="http_error_rate_5xx") Double httpServerErrorRate,
        @JsonProperty(value="average_response_time_ms") Double averageResponseTimeMs,
        @JsonProperty(value="db_active_connections") Long dbActiveConnections,
        @JsonProperty(value="db_connection_timeouts") Long dbConnectionTimeouts,
        @JsonProperty(value="thread_count") Long threadCount
) {}
