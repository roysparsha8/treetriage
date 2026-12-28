package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.dto.roles.RolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesResponseDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.RolesNotFoundException;
import org.microservicemanagement.treetriage.model.Roles;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RolesServiceTest {

    @Test
    void crudAndNotFoundWork() {
        RolesRepository repo = mock(RolesRepository.class);
        RolesService service = new RolesService(repo);

        Roles role = new Roles("ROLE_SRE");
        ReflectionTestUtils.setField(role, "id", 1L);

        when(repo.save(any(Roles.class))).thenAnswer(inv -> {
            Roles r = inv.getArgument(0);
            if (r.getId() == null) ReflectionTestUtils.setField(r, "id", 1L);
            return Mono.just(r);
        });

        RolesResponseDTO created = service.addRoles(new RolesPayloadDTO("sre")).block();
        assertThat(created).isEqualTo(new RolesResponseDTO(1L, "SRE"));

        when(repo.findById(1L)).thenReturn(Mono.just(role));
        assertThat(service.findRoles(1L).block()).isEqualTo(created);

        when(repo.findAll()).thenReturn(Flux.just(role));
        assertThat(service.findAllRoles().collectList().block()).containsExactly(created);

        assertThat(service.updateRoles(1L, new RolesUpdateDTO("developer")).block())
                .isEqualTo(new RolesResponseDTO(1L, "DEVELOPER"));
        assertThat(service.updateRoles(1L, new RolesUpdateDTO(null)).block())
                .isEqualTo(new RolesResponseDTO(1L, "DEVELOPER"));

        when(repo.delete(role)).thenReturn(Mono.empty());
        service.removeRoles(1L).block();
        verify(repo).delete(role);

        when(repo.findById(99L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findRoles(99L).block()).isInstanceOf(RolesNotFoundException.class);
        assertThatThrownBy(() -> service.removeRoles(99L).block()).isInstanceOf(RolesNotFoundException.class);
        assertThatThrownBy(() -> service.updateRoles(99L, new RolesUpdateDTO("x")).block()).isInstanceOf(RolesNotFoundException.class);

        when(repo.findAll()).thenReturn(Flux.empty());
        assertThatThrownBy(() -> service.findAllRoles().collectList().block()).isInstanceOf(RolesNotFoundException.class);
    }
}
