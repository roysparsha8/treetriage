package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.dto.systemtelemetry.*;
import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.exception.serviceexception.SystemTelemetryNotFoundException;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.microservicemanagement.treetriage.repository.SystemTelemetryRepository;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SystemTelemetryServiceTest {

    @Test
    void crudAndPartialUpdatesAndNotFoundWork() {
        SystemTelemetryRepository repo = mock(SystemTelemetryRepository.class);
        SystemTelemetryService service = new SystemTelemetryService(repo);

        Instant now = Instant.now();
        SystemTelemetry entity = new SystemTelemetry(
                now, "svc-a", Environment.PRODUCTION,
                50.0, 1024L, 1.0, 120.0, 10L, 1L, 100L
        );
        ReflectionTestUtils.setField(entity, "id", 1L);

        when(repo.save(any(SystemTelemetry.class))).thenAnswer(inv -> {
            SystemTelemetry st = inv.getArgument(0);
            if (st.getId() == null) ReflectionTestUtils.setField(st, "id", 1L);
            return Mono.just(st);
        });

        TelemetryPayloadDTO payload = new TelemetryPayloadDTO(
                now, "svc-a", Environment.PRODUCTION,
                new SystemMetricsPayloadDTO(50.0, 1024L, 1.0, 120.0, 10L, 1L, 100L)
        );
        TelemetryResponseDTO created = service.addSystemTelemetry(payload).block();
        assertThat(created.id()).isEqualTo(1L);
        assertThat(created.serviceId()).isEqualTo("svc-a");

        when(repo.findById(1L)).thenReturn(Mono.just(entity));
        assertThat(service.findSystemTelemetry(1L).block()).isEqualTo(created);

        when(repo.findAll()).thenReturn(Flux.just(entity));
        assertThat(service.findAllSystemTelemetry().collectList().block()).containsExactly(created);

        // Update with all null fields
        TelemetryResponseDTO noChange = service.updateSystemTelemetry(
                1L, new TelemetryUpdateDTO(null, null, null, null)
        ).block();
        assertThat(noChange.serviceId()).isEqualTo("svc-a");

        // Update with metrics having null fields
        TelemetryResponseDTO nullMetricsFields = service.updateSystemTelemetry(
                1L, new TelemetryUpdateDTO(null, null, null, new SystemMetricsDTO(null, null, null, null, null, null, null))
        ).block();
        assertThat(nullMetricsFields.metrics().cpuUtilization()).isEqualTo(50.0);

        // Full update
        TelemetryResponseDTO updated = service.updateSystemTelemetry(
                1L,
                new TelemetryUpdateDTO(
                        now.plusSeconds(10), "svc-b", Environment.STAGING,
                        new SystemMetricsDTO(80.0, 2048L, 2.5, 250.0, 20L, 3L, 200L)
                )
        ).block();
        assertThat(updated.serviceId()).isEqualTo("svc-b");
        assertThat(updated.environment()).isEqualTo(Environment.STAGING);
        assertThat(updated.metrics().cpuUtilization()).isEqualTo(80.0);

        when(repo.delete(entity)).thenReturn(Mono.empty());
        service.removeSystemTelemetry(1L).block();
        verify(repo).delete(entity);

        when(repo.findById(99L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findSystemTelemetry(99L).block()).isInstanceOf(SystemTelemetryNotFoundException.class);
        assertThatThrownBy(() -> service.removeSystemTelemetry(99L).block()).isInstanceOf(SystemTelemetryNotFoundException.class);
        assertThatThrownBy(() -> service.updateSystemTelemetry(99L, new TelemetryUpdateDTO(null, null, null, null)).block())
                .isInstanceOf(SystemTelemetryNotFoundException.class);

        when(repo.findAll()).thenReturn(Flux.empty());
        assertThatThrownBy(() -> service.findAllSystemTelemetry().collectList().block())
                .isInstanceOf(SystemTelemetryNotFoundException.class);
    }
}
