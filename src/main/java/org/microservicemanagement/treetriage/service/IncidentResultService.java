package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.dto.IncidentResultResponseDTO;
import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.repository.IncidentResultRepository;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.sqids.Sqids;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class IncidentResultService {
    private final IncidentResultRepository incidentResultRepository;
    private final SystemTelemetryRepository systemTelemetryRepository;
    private final Sqids sqids;

    public IncidentResultService(IncidentResultRepository incidentResultRepository, SystemTelemetryRepository systemTelemetryRepository, @Qualifier(value = "getSqids") Sqids sqids) {
        this.incidentResultRepository = incidentResultRepository;
        this.systemTelemetryRepository = systemTelemetryRepository;
        this.sqids = sqids;
    }

    private Mono<IncidentResultResponseDTO> createIncidentResultResponse(IncidentResult incidentResult) {
        Long systemTelemetryId = incidentResult.getSystemTelemetryId();
        return systemTelemetryRepository
                .findServiceIdentifier(systemTelemetryId)
                .map(serviceIdentifier -> new IncidentResultResponseDTO(
                        sqids.encode(List.of(incidentResult.getId())),
                        serviceIdentifier.serviceId(),
                        serviceIdentifier.environment(),
                        incidentResult.getClassificationResult()
                ));
    }

    public Flux<IncidentResultResponseDTO> streamIncidents(String lastCheckedHashId) {
        AtomicLong cursor = new AtomicLong(sqids.decode(lastCheckedHashId).getFirst());
        return Flux.interval(Duration.ZERO, Duration.ofSeconds(2L))
                .onBackpressureDrop()
                .concatMap(tick -> incidentResultRepository
                        .findLastIncidentResults(cursor.get(), 100)
                        .concatMap(this::createIncidentResultResponse)
                )
                .doOnNext(incidentResultResponseDTO -> cursor.set(sqids.decode(incidentResultResponseDTO.hashIncidentResultId()).getFirst()));
    }
}
