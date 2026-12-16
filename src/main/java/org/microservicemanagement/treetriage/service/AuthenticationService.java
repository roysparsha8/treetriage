package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.dto.authentication.AuthenticationRequestDTO;
import org.microservicemanagement.treetriage.dto.authentication.AuthenticationResponseDTO;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;

public interface AuthenticationService {
    Mono<ResponseEntity<AuthenticationResponseDTO>> authenticate(AuthenticationRequestDTO request);
}
