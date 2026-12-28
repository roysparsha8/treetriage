package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.component.authentication.KmsJwtEncoder;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationRequestDTO;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationResponseDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.UsersNotFoundException;
import org.microservicemanagement.treetriage.model.Roles;
import org.microservicemanagement.treetriage.model.Users;
import org.microservicemanagement.treetriage.model.UsersRoles;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PasswordAuthenticationServiceTest {

    @Test
    void authenticateSucceedsAndSetsCookie() {
        UsersRepository usersRepo = mock(UsersRepository.class);
        RolesRepository rolesRepo = mock(RolesRepository.class);
        UsersRolesRepository usersRolesRepo = mock(UsersRolesRepository.class);
        ReactiveAuthenticationManager authManager = mock(ReactiveAuthenticationManager.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        KmsJwtEncoder jwtEncoder = mock(KmsJwtEncoder.class);

        PasswordAuthenticationService service = new PasswordAuthenticationService(
                usersRepo, rolesRepo, usersRolesRepo, authManager, encoder, jwtEncoder
        );

        Users user = new Users("user@example.com", encoder.encode("secret"), true);
        ReflectionTestUtils.setField(user, "id", 7L);
        Roles role = new Roles("ROLE_ORG_ADMIN");
        ReflectionTestUtils.setField(role, "id", 3L);

        when(usersRepo.findByEmail("user@example.com")).thenReturn(Mono.just(user));
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(Mono.just(new UsernamePasswordAuthenticationToken("user@example.com", "secret")));
        when(usersRolesRepo.findAllByUserId(7L)).thenReturn(Flux.just(new UsersRoles(7L, 3L)));
        when(rolesRepo.findById(3L)).thenReturn(Mono.just(role));
        when(jwtEncoder.encode(7L, List.of("ORG_ADMIN"))).thenReturn(Mono.just("signed-jwt"));

        ResponseEntity<AuthenticationResponseDTO> response = service
                .authenticate(new AuthenticationRequestDTO("user@example.com", "secret"))
                .block();

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("access_token=signed-jwt");
        assertThat(response.getBody()).isEqualTo(new AuthenticationResponseDTO(7L, "user@example.com"));
    }

    @Test
    void authenticateThrowsWhenUserNotFoundOrPasswordMismatch() {
        UsersRepository usersRepo = mock(UsersRepository.class);
        RolesRepository rolesRepo = mock(RolesRepository.class);
        UsersRolesRepository usersRolesRepo = mock(UsersRolesRepository.class);
        ReactiveAuthenticationManager authManager = mock(ReactiveAuthenticationManager.class);
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        KmsJwtEncoder jwtEncoder = mock(KmsJwtEncoder.class);

        PasswordAuthenticationService service = new PasswordAuthenticationService(
                usersRepo, rolesRepo, usersRolesRepo, authManager, encoder, jwtEncoder
        );

        Users user = new Users("user@example.com", encoder.encode("secret"), true);
        when(usersRepo.findByEmail("user@example.com")).thenReturn(Mono.just(user));

        assertThatThrownBy(() -> service.authenticate(new AuthenticationRequestDTO("user@example.com", "wrong")).block())
                .isInstanceOf(UsersNotFoundException.class);

        assertThatThrownBy(() -> service.authenticate(new AuthenticationRequestDTO("user@example.com", null)).block())
                .isInstanceOf(UsersNotFoundException.class);

        when(usersRepo.findByEmail("missing@example.com")).thenReturn(Mono.empty());
        assertThatThrownBy(() -> service.authenticate(new AuthenticationRequestDTO("missing@example.com", "secret")).block())
                .isInstanceOf(UsersNotFoundException.class);
    }
}
