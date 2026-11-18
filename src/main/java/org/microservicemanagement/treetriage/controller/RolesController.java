package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.roles.RolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesResponseDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesUpdateDTO;
import org.microservicemanagement.treetriage.service.RolesService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/roles")
public class RolesController {
    private final RolesService service;

    public RolesController(RolesService service) {
        this.service = service;
    }

    @PostMapping(value = "/submit")
    public Mono<RolesResponseDTO> submitRoles(@Valid @RequestBody RolesPayloadDTO payload) {
        return service.addRoles(payload);
    }

    @DeleteMapping(value = "/delete/{id}")
    public Mono<Void> deleteRoles(@PathVariable @ObfuscateId Long id) {
        return service.removeRoles(id);
    }

    @GetMapping(value = "/{id}")
    public Mono<RolesResponseDTO> readRoles(@PathVariable @ObfuscateId Long id) {
        return service.findRoles(id);
    }

    @GetMapping(value = "/all")
    public Flux<RolesResponseDTO> readAllRoles() {
        return service.findAllRoles();
    }

    @PatchMapping(value = "/update/{id}")
    public Mono<RolesResponseDTO> updateRoles(@PathVariable @ObfuscateId Long id, @RequestBody RolesUpdateDTO update) {
        return service.updateRoles(id, update);
    }
}
