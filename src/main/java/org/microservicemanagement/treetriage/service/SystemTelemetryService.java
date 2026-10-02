package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.component.TelemetryEventPublisher;
import org.microservicemanagement.treetriage.dto.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.dto.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.microservicemanagement.treetriage.utils.ResponseDTOGenerator;
import org.microservicemanagement.treetriage.utils.SystemTelemetryConverter;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class SystemTelemetryService {
    private final SystemTelemetryRepository systemTelemetryRepository;
    private final TelemetryEventPublisher telemetryEventPublisher;

    public SystemTelemetryService(SystemTelemetryRepository systemTelemetryRepository, TelemetryEventPublisher telemetryEventPublisher) {
        this.systemTelemetryRepository = systemTelemetryRepository;
        this.telemetryEventPublisher = telemetryEventPublisher;
    }

    public Mono<TelemetryResponseDTO> addTelemetry(TelemetryPayloadDTO telemetryPayloadDTO) {
        return systemTelemetryRepository.save(SystemTelemetryConverter.dtoToModel(telemetryPayloadDTO))
                .map(ResponseDTOGenerator::createTelemetryResponseDTO);
    }

}
