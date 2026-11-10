package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.dto.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.dto.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.stereotype.Service;
import org.sqids.Sqids;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class SystemTelemetryService {
    private final SystemTelemetryRepository systemTelemetryRepository;
    private final Sqids sqids;

    public SystemTelemetryService(SystemTelemetryRepository systemTelemetryRepository, Sqids sqids) {
        this.systemTelemetryRepository = systemTelemetryRepository;
        this.sqids = sqids;
    }

    private SystemTelemetry dtoToModel(TelemetryPayloadDTO telemetryPayloadDTO) {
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

    private TelemetryResponseDTO createTelemetryResponseDTO(SystemTelemetry systemTelemetry) {
        return new TelemetryResponseDTO(sqids.encode(List.of(systemTelemetry.getId())), systemTelemetry.getTimestamp());
    }

    public Mono<TelemetryResponseDTO> addTelemetry(TelemetryPayloadDTO telemetryPayloadDTO) {
        return systemTelemetryRepository.save(dtoToModel(telemetryPayloadDTO))
                .map(this::createTelemetryResponseDTO);
    }

}
