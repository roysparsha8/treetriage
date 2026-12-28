package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultPayloadDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultResponseDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.IncidentResultNotFoundException;
import org.microservicemanagement.treetriage.exception.serviceexception.SystemTelemetryNotFoundException;
import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.repository.IncidentResultRepository;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class IncidentResultService {
    private final IncidentResultRepository incidentResultRepository;
    private final SystemTelemetryRepository systemTelemetryRepository;

    public IncidentResultService(IncidentResultRepository incidentResultRepository, SystemTelemetryRepository systemTelemetryRepository) {
        this.incidentResultRepository = incidentResultRepository;
        this.systemTelemetryRepository = systemTelemetryRepository;
    }

    private Mono<IncidentResultResponseDTO> createIncidentResultResponse(IncidentResult incidentResult) {
        Long systemTelemetryId = incidentResult.getSystemTelemetryId();
        return systemTelemetryRepository
                .findServiceIdentifier(systemTelemetryId)
                .switchIfEmpty(Mono.error(new SystemTelemetryNotFoundException("System Telemetry not found")))
                .map(serviceIdentifier -> new IncidentResultResponseDTO(
                        incidentResult.getId(),
                        serviceIdentifier.serviceId(),
                        serviceIdentifier.environment(),
                        incidentResult.getClassificationResult()
                ));
    }

    private IncidentResult dtoToModel(IncidentResultPayloadDTO payload) {
        return new IncidentResult(
                payload.timestamp(),
                payload.systemTelemetryId(),
                payload.decisionTreeId(),
                payload.classificationResult()
        );
    }

    private void updateIncidentResult(IncidentResult incidentResult, IncidentResultUpdateDTO update) {
        incidentResult.setTimestamp(update.timestamp() != null ? update.timestamp() : incidentResult.getTimestamp());
        incidentResult.setSystemTelemetryId(update.systemTelemetryId() != null ? update.systemTelemetryId() : incidentResult.getSystemTelemetryId());
        incidentResult.setDecisionTreeId(update.decisionTreeId() != null ? update.decisionTreeId() : incidentResult.getDecisionTreeId());
        incidentResult.setClassificationResult(update.classificationResult() != null ? update.classificationResult() : incidentResult.getClassificationResult());
    }

    public Flux<IncidentResultResponseDTO> streamIncidents(Long lastId) {
        AtomicLong cursor = new AtomicLong(lastId != null ? lastId : 0L);
        return Flux.interval(Duration.ZERO, Duration.ofSeconds(2L))
                .onBackpressureDrop()
                .concatMap(tick -> incidentResultRepository
                        .findLastIncidentResults(cursor.get(), 100)
                        .concatMap(this::createIncidentResultResponse)
                )
                .doOnNext(incidentResultResponseDTO -> cursor.set(incidentResultResponseDTO.id()));
    }

    @Own(resourceType = "incident_result")
    public Mono<IncidentResultResponseDTO> addIncidentResult(IncidentResultPayloadDTO payload) {
        return incidentResultRepository.save(dtoToModel(payload))
                .flatMap(this::createIncidentResultResponse);
    }

    public Mono<Void> removeIncidentResult(Long id) {
        return incidentResultRepository.findById(id)
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(incidentResultRepository::delete);
    }

    public Mono<IncidentResultResponseDTO> findIncidentResult(Long id) {
        return incidentResultRepository.findById(id)
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(this::createIncidentResultResponse);
    }

    public Flux<IncidentResultResponseDTO> findAllIncidentResult() {
        return incidentResultRepository.findAll()
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(this::createIncidentResultResponse);
    }

    public Mono<IncidentResultResponseDTO> updateIncidentResult(Long id, IncidentResultUpdateDTO update) {
        return incidentResultRepository.findById(id)
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(incidentResult -> {
                    updateIncidentResult(incidentResult, update);
                    return incidentResultRepository.save(incidentResult);
                })
                .flatMap(this::createIncidentResultResponse);
    }
}
