package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesResponseDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesUpdateDTO;
import org.microservicemanagement.treetriage.service.UsersRolesService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/roleassignment")
public class UsersRolesController {
    private final UsersRolesService service;

    public UsersRolesController(UsersRolesService service) {
        this.service = service;
    }

    @PostMapping(value = "/submit")
    public Mono<UsersRolesResponseDTO> submitUsersRoles(@Valid @RequestBody UsersRolesPayloadDTO payload) {
        return service.addUsersRoles(payload);
    }

    @DeleteMapping(value = "/delete/{id}")
    public Mono<Void> deleteUsersRoles(@PathVariable @ObfuscateId Long id) {
        return service.removeUsersRoles(id);
    }

    @GetMapping(value = "/{id}")
    public Mono<UsersRolesResponseDTO> readUsersRoles(@PathVariable @ObfuscateId Long id) {
        return service.findUsersRoles(id);
    }

    @GetMapping(value = "/all")
    public Flux<UsersRolesResponseDTO> readAllUsersRoles() {
        return service.findAllUsersRoles();
    }

    @PatchMapping(value = "/update/{id}")
    public Mono<UsersRolesResponseDTO> updateUsersRoles(@PathVariable @ObfuscateId Long id, @RequestBody UsersRolesUpdateDTO update) {
        return service.updateUsersRoles(id, update);
    }
}
