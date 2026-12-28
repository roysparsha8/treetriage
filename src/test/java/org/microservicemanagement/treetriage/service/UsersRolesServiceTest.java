package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesResponseDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.UsersRolesNotFoundException;
import org.microservicemanagement.treetriage.model.UsersRoles;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsersRolesServiceTest {

    @Test
    void crudAndNotFoundWork() {
        UsersRolesRepository repo = mock(UsersRolesRepository.class);
        UsersRolesService service = new UsersRolesService(repo);

        UsersRoles mapping = new UsersRoles(10L, 2L);
        ReflectionTestUtils.setField(mapping, "id", 1L);

        when(repo.save(any(UsersRoles.class))).thenAnswer(inv -> {
            UsersRoles ur = inv.getArgument(0);
            if (ur.getId() == null) ReflectionTestUtils.setField(ur, "id", 1L);
            return Mono.just(ur);
        });

        UsersRolesResponseDTO created = service.addUsersRoles(new UsersRolesPayloadDTO(10L, 2L)).block();
        assertThat(created).isEqualTo(new UsersRolesResponseDTO(1L, 10L, 2L));

        when(repo.findById(1L)).thenReturn(Mono.just(mapping));
        assertThat(service.findUsersRoles(1L).block()).isEqualTo(created);

        when(repo.findAll()).thenReturn(Flux.just(mapping));
        assertThat(service.findAllUsersRoles().collectList().block()).containsExactly(created);

        assertThat(service.updateUsersRoles(1L, new UsersRolesUpdateDTO(11L, 3L)).block())
                .isEqualTo(new UsersRolesResponseDTO(1L, 11L, 3L));
        assertThat(service.updateUsersRoles(1L, new UsersRolesUpdateDTO(null, null)).block())
                .isEqualTo(new UsersRolesResponseDTO(1L, 11L, 3L));

        when(repo.delete(mapping)).thenReturn(Mono.empty());
        service.removeUsersRoles(1L).block();
        verify(repo).delete(mapping);

        when(repo.findById(99L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findUsersRoles(99L).block()).isInstanceOf(UsersRolesNotFoundException.class);
        assertThatThrownBy(() -> service.removeUsersRoles(99L).block()).isInstanceOf(UsersRolesNotFoundException.class);
        assertThatThrownBy(() -> service.updateUsersRoles(99L, new UsersRolesUpdateDTO(1L, 1L)).block())
                .isInstanceOf(UsersRolesNotFoundException.class);

        when(repo.findAll()).thenReturn(Flux.empty());
        assertThatThrownBy(() -> service.findAllUsersRoles().collectList().block())
                .isInstanceOf(UsersRolesNotFoundException.class);
    }
}
