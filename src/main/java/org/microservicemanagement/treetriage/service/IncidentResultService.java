package org.microservicemanagement.treetriage.service;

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

    private IncidentResult dtoToModel(IncidentResultPayloadDTO incidentResultPayloadDTO) {
        return new IncidentResult(
                incidentResultPayloadDTO.timestamp(),
                incidentResultPayloadDTO.systemTelemetryId(),
                incidentResultPayloadDTO.decisionTreeId(),
                incidentResultPayloadDTO.classificationResult()
        );
    }

    private void updateIncidentResult(IncidentResult incidentResult, IncidentResultUpdateDTO incidentResultUpdateDTO) {
        incidentResult.setTimestamp(incidentResultUpdateDTO.timestamp() != null ? incidentResultUpdateDTO.timestamp() : incidentResult.getTimestamp());
        incidentResult.setSystemTelemetryId(incidentResultUpdateDTO.systemTelemetryId() != null ? incidentResultUpdateDTO.systemTelemetryId() : incidentResult.getSystemTelemetryId());
        incidentResult.setDecisionTreeId(incidentResultUpdateDTO.decisionTreeId() != null ? incidentResultUpdateDTO.decisionTreeId() : incidentResult.getDecisionTreeId());
        incidentResult.setClassificationResult(incidentResultUpdateDTO.classificationResult() != null ? incidentResultUpdateDTO.classificationResult() : incidentResult.getClassificationResult());
    }

    public Flux<IncidentResultResponseDTO> streamIncidents(Long lastCheckedId) {
        AtomicLong cursor = new AtomicLong(lastCheckedId);
        return Flux.interval(Duration.ZERO, Duration.ofSeconds(2L))
                .onBackpressureDrop()
                .concatMap(tick -> incidentResultRepository
                        .findLastIncidentResults(cursor.get(), 100)
                        .concatMap(this::createIncidentResultResponse)
                )
                .doOnNext(incidentResultResponseDTO -> cursor.set(incidentResultResponseDTO.incidentResultId()));
    }

    public Mono<IncidentResultResponseDTO> addIncidentResult(IncidentResultPayloadDTO incidentResultPayloadDTO) {
        return incidentResultRepository.save(dtoToModel(incidentResultPayloadDTO))
                .flatMap(this::createIncidentResultResponse);
    }

    public Mono<Void> removeIncidentResult(Long incidentResultId) {
        return incidentResultRepository.findById(incidentResultId)
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(incidentResultRepository::delete);
    }

    public Mono<IncidentResultResponseDTO> findIncidentResult(Long incidentResultId) {
        return incidentResultRepository.findById(incidentResultId)
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(this::createIncidentResultResponse);
    }

    public Mono<IncidentResultResponseDTO> updateIncidentResult(Long incidentResultId, IncidentResultUpdateDTO incidentResultUpdateDTO) {
        return incidentResultRepository.findById(incidentResultId)
                .switchIfEmpty(Mono.error(new IncidentResultNotFoundException("Incident Result not found")))
                .flatMap(incidentResult -> {
                    updateIncidentResult(incidentResult, incidentResultUpdateDTO);
                    return incidentResultRepository.save(incidentResult);
                })
                .flatMap(this::createIncidentResultResponse);
    }
}
