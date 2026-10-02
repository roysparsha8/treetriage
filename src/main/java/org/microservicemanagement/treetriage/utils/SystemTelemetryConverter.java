package org.microservicemanagement.treetriage.utils;

import org.microservicemanagement.treetriage.dto.SystemMetricsDTO;
import org.microservicemanagement.treetriage.dto.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.model.SystemTelemetry;

public class SystemTelemetryConverter {
    private SystemTelemetryConverter() {}

    public static SystemTelemetry dtoToModel(TelemetryPayloadDTO telemetryPayloadDTO) {
        return new SystemTelemetry(
                telemetryPayloadDTO.timestamp(),
                telemetryPayloadDTO.serviceId(),
                telemetryPayloadDTO.environment(),
                telemetryPayloadDTO.metrics().cpuUtilization(),
                telemetryPayloadDTO.metrics().memoryUsageBytes(),
                telemetryPayloadDTO.metrics().httpServerErrorRate(),
                telemetryPayloadDTO.metrics().averageResponseTimeMs(),
                telemetryPayloadDTO.metrics().dbActiveConnections(),
                telemetryPayloadDTO.metrics().dbConnectionTimeouts(),
                telemetryPayloadDTO.metrics().threadCount()
        );
    }

    public static TelemetryPayloadDTO modelToDTO(SystemTelemetry systemTelemetry) {
        return new TelemetryPayloadDTO(
                systemTelemetry.getTimestamp(),
                systemTelemetry.getServiceId(),
                systemTelemetry.getEnvironment(),
                new SystemMetricsDTO(
                        systemTelemetry.getCpuUtilization(),
                        systemTelemetry.getMemoryUsageBytes(),
                        systemTelemetry.getHttpServerErrorRate(),
                        systemTelemetry.getAverageResponseTimeMs(),
                        systemTelemetry.getDbActiveConnections(),
                        systemTelemetry.getDbConnectionTimeouts(),
                        systemTelemetry.getThreadCount()
                )
        );
    }

}
