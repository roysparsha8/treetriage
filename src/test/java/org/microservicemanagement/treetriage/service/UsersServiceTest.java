package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.dto.users.UsersPayloadDTO;
import org.microservicemanagement.treetriage.dto.users.UsersResponseDTO;
import org.microservicemanagement.treetriage.dto.users.UsersUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.UsersNotFoundException;
import org.microservicemanagement.treetriage.model.Users;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsersServiceTest {

    @Test
    void crudAndPasswordEncodingAndNotFoundWork() {
        UsersRepository repo = mock(UsersRepository.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        UsersService service = new UsersService(repo, encoder);

        Users user = new Users("a@b.com", encoder.encode("pw"), true);
        ReflectionTestUtils.setField(user, "id", 1L);

        when(repo.save(any(Users.class))).thenAnswer(inv -> {
            Users u = inv.getArgument(0);
            if (u.getId() == null) ReflectionTestUtils.setField(u, "id", 1L);
            return Mono.just(u);
        });

        UsersResponseDTO createdWithActive = service.addUsers(new UsersPayloadDTO("a@b.com", "pw", true)).block();
        assertThat(createdWithActive).isEqualTo(new UsersResponseDTO(1L, "a@b.com", true));

        UsersResponseDTO createdWithoutActive = service.addUsers(new UsersPayloadDTO("c@d.com", "pw", null)).block();
        assertThat(createdWithoutActive.email()).isEqualTo("c@d.com");

        when(repo.findById(1L)).thenReturn(Mono.just(user));
        assertThat(service.findUsers(1L).block()).isEqualTo(createdWithActive);

        when(repo.findAll()).thenReturn(Flux.just(user));
        assertThat(service.findAllUsers().collectList().block()).containsExactly(createdWithActive);

        // Update with password
        UsersResponseDTO updatedWithPw = service.updateUsers(1L, new UsersUpdateDTO("new@b.com", "newpw", false)).block();
        assertThat(updatedWithPw).isEqualTo(new UsersResponseDTO(1L, "new@b.com", false));

        // Update without password (null fields)
        UsersResponseDTO updatedNoPw = service.updateUsers(1L, new UsersUpdateDTO(null, null, null)).block();
        assertThat(updatedNoPw.email()).isEqualTo("new@b.com");

        when(repo.delete(user)).thenReturn(Mono.empty());
        service.removeUsers(1L).block();
        verify(repo).delete(user);

        when(repo.findById(99L)).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.findUsers(99L).block()).isInstanceOf(UsersNotFoundException.class);
        assertThatThrownBy(() -> service.removeUsers(99L).block()).isInstanceOf(UsersNotFoundException.class);
        assertThatThrownBy(() -> service.updateUsers(99L, new UsersUpdateDTO(null, null, null)).block())
                .isInstanceOf(UsersNotFoundException.class);

        when(repo.findAll()).thenReturn(Flux.empty());
        assertThatThrownBy(() -> service.findAllUsers().collectList().block()).isInstanceOf(UsersNotFoundException.class);
    }
}
