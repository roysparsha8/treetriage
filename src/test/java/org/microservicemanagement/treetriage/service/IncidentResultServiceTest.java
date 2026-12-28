package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.data.services.ServiceIdentifier;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultPayloadDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultResponseDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultUpdateDTO;
import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.exception.serviceexception.IncidentResultNotFoundException;
import org.microservicemanagement.treetriage.exception.serviceexception.SystemTelemetryNotFoundException;
import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.repository.IncidentResultRepository;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class IncidentResultServiceTest {

    @Test
    void crudAndStreamIncidentsWorkAndHandleNotFound() {
        IncidentResultRepository incidentRepo = mock(IncidentResultRepository.class);
        SystemTelemetryRepository telemetryRepo = mock(SystemTelemetryRepository.class);
        IncidentResultService service = new IncidentResultService(incidentRepo, telemetryRepo);

        Instant now = Instant.now();
        IncidentResult saved = new IncidentResult(now, 10L, 1L, "memory_leak");
        ReflectionTestUtils.setField(saved, "id", 100L);
        ServiceIdentifier svcId = new ServiceIdentifier("auth-svc", Environment.PRODUCTION);

        when(incidentRepo.save(any(IncidentResult.class))).thenAnswer(inv -> {
            IncidentResult ir = inv.getArgument(0);
            if (ir.getId() == null) {
                ReflectionTestUtils.setField(ir, "id", 100L);
            }
            return Mono.just(ir);
        });
        when(telemetryRepo.findServiceIdentifier(10L)).thenReturn(Mono.just(svcId));

        IncidentResultResponseDTO created = service.addIncidentResult(
                new IncidentResultPayloadDTO(now, 10L, 1L, "memory_leak")
        ).block();
        assertThat(created).isEqualTo(new IncidentResultResponseDTO(100L, "auth-svc", Environment.PRODUCTION, "memory_leak"));

        when(incidentRepo.findById(100L)).thenReturn(Mono.just(saved));
        assertThat(service.findIncidentResult(100L).block()).isEqualTo(created);

        when(incidentRepo.findAll()).thenReturn(Flux.just(saved));
        assertThat(service.findAllIncidentResult().collectList().block()).containsExactly(created);

        IncidentResultResponseDTO updated = service.updateIncidentResult(
                100L,
                new IncidentResultUpdateDTO(null, null, null, "healthy")
        ).block();
        assertThat(updated.classificationResult()).isEqualTo("healthy");

        IncidentResultResponseDTO updatedAllFields = service.updateIncidentResult(
                100L,
                new IncidentResultUpdateDTO(now.plusSeconds(5), 10L, 2L, "network_regression")
        ).block();
        assertThat(updatedAllFields.classificationResult()).isEqualTo("network_regression");

        when(incidentRepo.delete(saved)).thenReturn(Mono.empty());
        service.removeIncidentResult(100L).block();
        verify(incidentRepo).delete(saved);

        // Stream with null lastId (initial connection)
        when(incidentRepo.findLastIncidentResults(0L, 100)).thenReturn(Flux.just(saved));
        List<IncidentResultResponseDTO> streamed = service.streamIncidents(null).take(1).collectList().block();
        assertThat(streamed).hasSize(1);

        // Not found paths
        when(incidentRepo.findById(999L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findIncidentResult(999L).block()).isInstanceOf(IncidentResultNotFoundException.class);
        assertThatThrownBy(() -> service.removeIncidentResult(999L).block()).isInstanceOf(IncidentResultNotFoundException.class);
        assertThatThrownBy(() -> service.updateIncidentResult(999L, new IncidentResultUpdateDTO(null, null, null, "x")).block())
                .isInstanceOf(IncidentResultNotFoundException.class);

        when(incidentRepo.findAll()).thenReturn(Flux.empty());
        assertThatThrownBy(() -> service.findAllIncidentResult().collectList().block()).isInstanceOf(IncidentResultNotFoundException.class);

        when(incidentRepo.findById(100L)).thenReturn(Mono.just(saved));
        when(telemetryRepo.findServiceIdentifier(10L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findIncidentResult(100L).block()).isInstanceOf(SystemTelemetryNotFoundException.class);
    }
}
