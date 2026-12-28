package org.microservicemanagement.treetriage.service;

import jakarta.validation.constraints.NotNull;
import org.microservicemanagement.treetriage.component.authentication.KmsJwtEncoder;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationRequestDTO;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationResponseDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.UsersNotFoundException;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class PasswordAuthenticationService {
    private final UsersRepository userRepository;
    private final RolesRepository rolesRepository;
    private final UsersRolesRepository usersRolesRepository;
    private final ReactiveAuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final KmsJwtEncoder jwtEncoder;

    public PasswordAuthenticationService(
            UsersRepository userRepository,
            RolesRepository rolesRepository,
            UsersRolesRepository usersRolesRepository,
            @Qualifier(value = "passwordAuthenticationManager") ReactiveAuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder,
            KmsJwtEncoder jwtEncoder
    ) {
        this.userRepository = userRepository;
        this.rolesRepository = rolesRepository;
        this.usersRolesRepository = usersRolesRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public Mono<ResponseEntity<AuthenticationResponseDTO>> authenticate(@NotNull AuthenticationRequestDTO request) {
        return userRepository.findByEmail(request.email())
                .filter(users -> (request.password() != null && passwordEncoder.matches(request.password(), users.getPasswordHash())))
                .switchIfEmpty(Mono.error(new UsersNotFoundException("User with specified credentials not found")))
                .flatMap(users -> authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password())).then(Mono.just(users)))
                .flatMap(users -> usersRolesRepository.findAllByUserId(users.getId())
                        .flatMap(usersRoles -> rolesRepository.findById(usersRoles.getRoleId()))
                        .map(roles -> roles.getRoleName().substring(5))
                        .collectList()
                        .flatMap(rolesStringList -> jwtEncoder.encode(users.getId(), rolesStringList))
                        .map(jwtString -> {
                            ResponseCookie cookie = ResponseCookie.from("access_token", jwtString)
                                    .httpOnly(true).secure(true)
                                    .sameSite("Strict")
                                    .path("/")
                                    .maxAge(Duration.ofDays(366L))
                                    .build();
                            AuthenticationResponseDTO response = new AuthenticationResponseDTO(users.getId(), users.getEmail());
                            return ResponseEntity.ok()
                                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                                    .body(response);
                        })
                );
    }
}
