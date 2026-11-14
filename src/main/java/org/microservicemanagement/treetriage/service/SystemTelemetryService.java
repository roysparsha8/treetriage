package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.dto.systemtelemetry.SystemMetricsDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.SystemTelemetryNotFoundException;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class SystemTelemetryService {
    private final SystemTelemetryRepository repository;

    public SystemTelemetryService(SystemTelemetryRepository repository) {
        this.repository = repository;
    }

    private SystemTelemetry dtoToModel(TelemetryPayloadDTO payload) {
        return new SystemTelemetry(
                payload.timestamp(),
                payload.serviceId(),
                payload.environment(),
                payload.metrics().cpuUtilization(),
                payload.metrics().memoryUsageBytes(),
                payload.metrics().httpServerErrorRate(),
                payload.metrics().averageResponseTimeMs(),
                payload.metrics().dbActiveConnections(),
                payload.metrics().dbConnectionTimeouts(),
                payload.metrics().threadCount()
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

    private void updateSystemTelemetry(SystemTelemetry systemTelemetry, TelemetryUpdateDTO update) {
        systemTelemetry.setTimestamp(update.timestamp() != null ? update.timestamp() : systemTelemetry.getTimestamp());
        systemTelemetry.setServiceId(update.serviceId() != null ? update.serviceId() : systemTelemetry.getServiceId());
        systemTelemetry.setEnvironment(update.environment() != null ? update.environment() : systemTelemetry.getEnvironment());
        systemTelemetry.setCpuUtilization(update.metrics() != null && update.metrics().cpuUtilization() != null ? update.metrics().cpuUtilization() : systemTelemetry.getCpuUtilization());
        systemTelemetry.setMemoryUsageBytes(update.metrics() != null && update.metrics().memoryUsageBytes() != null ? update.metrics().memoryUsageBytes() : systemTelemetry.getMemoryUsageBytes());
        systemTelemetry.setHttpServerErrorRate(update.metrics() != null && update.metrics().httpServerErrorRate() != null ? update.metrics().httpServerErrorRate() : systemTelemetry.getHttpServerErrorRate());
        systemTelemetry.setAverageResponseTimeMs(update.metrics() != null && update.metrics().averageResponseTimeMs() != null ? update.metrics().averageResponseTimeMs() : systemTelemetry.getAverageResponseTimeMs());
        systemTelemetry.setDbActiveConnections(update.metrics() != null && update.metrics().dbActiveConnections() != null ? update.metrics().dbActiveConnections() : systemTelemetry.getDbActiveConnections());
        systemTelemetry.setDbConnectionTimeouts(update.metrics() != null && update.metrics().dbConnectionTimeouts() != null ? update.metrics().dbConnectionTimeouts() : systemTelemetry.getDbConnectionTimeouts());
        systemTelemetry.setThreadCount(update.metrics() != null && update.metrics().threadCount() != null ? update.metrics().threadCount() : systemTelemetry.getThreadCount());
    }

    public Mono<TelemetryResponseDTO> addSystemTelemetry(TelemetryPayloadDTO payload) {
        return repository.save(dtoToModel(payload))
                .map(this::createTelemetryResponseDTO);
    }

    public Mono<Void> removeSystemTelemetry(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .flatMap(repository::delete);
    }

    public Mono<TelemetryPayloadDTO> findSystemTelemetry(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .map(this::createTelemetryPayloadDTO);
    }

    public Flux<TelemetryPayloadDTO> findAllSystemTelemetry() {
        return repository.findAll()
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .map(this::createTelemetryPayloadDTO);
    }

    public Mono<TelemetryResponseDTO> updateSystemTelemetry(Long id, TelemetryUpdateDTO update) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .flatMap(systemTelemetry -> {
                    updateSystemTelemetry(systemTelemetry, update);
                    return repository.save(systemTelemetry);
                })
                .map(this::createTelemetryResponseDTO);
    }
}
