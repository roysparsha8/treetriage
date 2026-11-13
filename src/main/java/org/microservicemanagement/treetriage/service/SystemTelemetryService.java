package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.dto.systemtelemetry.SystemMetricsDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.SystemTelemetryNotFoundException;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class SystemTelemetryService {
    private final SystemTelemetryRepository systemTelemetryRepository;

    public SystemTelemetryService(SystemTelemetryRepository systemTelemetryRepository) {
        this.systemTelemetryRepository = systemTelemetryRepository;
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
        return new TelemetryResponseDTO(systemTelemetry.getId(), systemTelemetry.getTimestamp());
    }

    private TelemetryPayloadDTO createTelemetryPayloadDTO(SystemTelemetry systemTelemetry) {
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

    private void updateSystemTelemetry(SystemTelemetry systemTelemetry, TelemetryUpdateDTO telemetryUpdateDTO) {
        systemTelemetry.setTimestamp(telemetryUpdateDTO.timestamp() != null ? telemetryUpdateDTO.timestamp() : systemTelemetry.getTimestamp());
        systemTelemetry.setServiceId(telemetryUpdateDTO.serviceId() != null ? telemetryUpdateDTO.serviceId() : systemTelemetry.getServiceId());
        systemTelemetry.setEnvironment(telemetryUpdateDTO.environment() != null ? telemetryUpdateDTO.environment() : systemTelemetry.getEnvironment());
        systemTelemetry.setCpuUtilization(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().cpuUtilization() != null ? telemetryUpdateDTO.metrics().cpuUtilization() : systemTelemetry.getCpuUtilization());
        systemTelemetry.setMemoryUsageBytes(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().memoryUsageBytes() != null ? telemetryUpdateDTO.metrics().memoryUsageBytes() : systemTelemetry.getMemoryUsageBytes());
        systemTelemetry.setHttpServerErrorRate(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().httpServerErrorRate() != null ? telemetryUpdateDTO.metrics().httpServerErrorRate() : systemTelemetry.getHttpServerErrorRate());
        systemTelemetry.setAverageResponseTimeMs(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().averageResponseTimeMs() != null ? telemetryUpdateDTO.metrics().averageResponseTimeMs() : systemTelemetry.getAverageResponseTimeMs());
        systemTelemetry.setDbActiveConnections(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().dbActiveConnections() != null ? telemetryUpdateDTO.metrics().dbActiveConnections() : systemTelemetry.getDbActiveConnections());
        systemTelemetry.setDbConnectionTimeouts(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().dbConnectionTimeouts() != null ? telemetryUpdateDTO.metrics().dbConnectionTimeouts() : systemTelemetry.getDbConnectionTimeouts());
        systemTelemetry.setThreadCount(telemetryUpdateDTO.metrics() != null && telemetryUpdateDTO.metrics().threadCount() != null ? telemetryUpdateDTO.metrics().threadCount() : systemTelemetry.getThreadCount());
    }

    public Mono<TelemetryResponseDTO> addSystemTelemetry(TelemetryPayloadDTO telemetryPayloadDTO) {
        return systemTelemetryRepository.save(dtoToModel(telemetryPayloadDTO))
                .map(this::createTelemetryResponseDTO);
    }

    public Mono<Void> removeSystemTelemetry(Long systemTelemetryId) {
        return systemTelemetryRepository.findById(systemTelemetryId)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .flatMap(systemTelemetryRepository::delete);
    }

    public Mono<TelemetryPayloadDTO> findSystemTelemetry(Long systemTelemetryId) {
        return systemTelemetryRepository.findById(systemTelemetryId)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .map(this::createTelemetryPayloadDTO);
    }

    public Mono<TelemetryResponseDTO> updateSystemTelemetry(Long id, TelemetryUpdateDTO telemetryUpdateDTO) {
        return systemTelemetryRepository.findById(id)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .flatMap(systemTelemetry -> {
                    updateSystemTelemetry(systemTelemetry, telemetryUpdateDTO);
                    return systemTelemetryRepository.save(systemTelemetry);
                })
                .map(this::createTelemetryResponseDTO);
    }
}
