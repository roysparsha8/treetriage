package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationRequestDTO;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationResponseDTO;
import org.microservicemanagement.treetriage.service.PasswordAuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/auth")
public class AuthenticationController {
    private final PasswordAuthenticationService passwordAuthenticationService;

    public AuthenticationController(PasswordAuthenticationService passwordAuthenticationService) {
        this.passwordAuthenticationService = passwordAuthenticationService;
    }

    @PostMapping(value = "/login")
    public Mono<ResponseEntity<AuthenticationResponseDTO>> authenticatePayload(@Valid @RequestBody AuthenticationRequestDTO request) {
        return passwordAuthenticationService.authenticate(request);
    }
}
