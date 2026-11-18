package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.users.UsersPayloadDTO;
import org.microservicemanagement.treetriage.dto.users.UsersResponseDTO;
import org.microservicemanagement.treetriage.dto.users.UsersUpdateDTO;
import org.microservicemanagement.treetriage.service.UsersService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/users")
public class UsersController {
    private final UsersService service;

    public UsersController(UsersService service) {
        this.service = service;
    }

    @PostMapping(value = "/submit")
    public Mono<UsersResponseDTO> submitUsers(@Valid @RequestBody UsersPayloadDTO payload) {
        return service.addUsers(payload);
    }

    @DeleteMapping(value = "/delete/{id}")
    public Mono<Void> deleteUsers(@PathVariable @ObfuscateId Long id) {
        return service.removeUsers(id);
    }

    @GetMapping(value = "/{id}")
    public Mono<UsersResponseDTO> readUsers(@PathVariable @ObfuscateId Long id) {
        return service.findUsers(id);
    }

    @GetMapping(value = "/all")
    public Flux<UsersResponseDTO> readAllUsers() {
        return service.findAllUsers();
    }

    @PatchMapping(value = "/update/{id}")
    public Mono<UsersResponseDTO> updateUsers(@PathVariable @ObfuscateId Long id, @RequestBody UsersUpdateDTO update) {
        return service.updateUsers(id, update);
    }
}
