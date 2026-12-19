package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.dto.roles.RolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesResponseDTO;
import org.microservicemanagement.treetriage.dto.roles.RolesUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.RolesNotFoundException;
import org.microservicemanagement.treetriage.model.Roles;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class RolesService {
    private final RolesRepository repository;

    public RolesService(RolesRepository repository) {
        this.repository = repository;
    }

    private String addPrefixRoleName(String roleName) {
        return "ROLE_" + roleName.toUpperCase();
    }

    private String removePrefixRoleName(String prefixRoleName) {
        return prefixRoleName.substring(5);
    }

    private Roles dtoToModel(RolesPayloadDTO payload) {
        return new Roles(addPrefixRoleName(payload.roleName()));
    }

    private RolesResponseDTO createRolesResponseDTO(Roles roles) {
        return new RolesResponseDTO(roles.getId(), removePrefixRoleName(roles.getRoleName()));
    }

    private void updateRoles(Roles roles, RolesUpdateDTO update) {
        roles.setRoleName(update.roleName() != null ? addPrefixRoleName(update.roleName()) : roles.getRoleName());
    }

    @Own(resourceType = "roles")
    public Mono<RolesResponseDTO> addRoles(RolesPayloadDTO payload) {
        return repository.save(dtoToModel(payload)).map(this::createRolesResponseDTO);
    }

    public Mono<Void> removeRoles(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new RolesNotFoundException("Role with specified id not found")))
                .flatMap(repository::delete);
    }

    public Mono<RolesResponseDTO> findRoles(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new RolesNotFoundException("Role with specified id not found")))
                .map(this::createRolesResponseDTO);
    }

    public Flux<RolesResponseDTO> findAllRoles() {
        return repository.findAll()
                .switchIfEmpty(Mono.error(new RolesNotFoundException("Role with specified id not found")))
                .map(this::createRolesResponseDTO);
    }

    public Mono<RolesResponseDTO> updateRoles(Long id, RolesUpdateDTO update) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new RolesNotFoundException("Role with specified id not found")))
                .flatMap(roles -> {
                    updateRoles(roles, update);
                    return repository.save(roles);
                })
                .map(this::createRolesResponseDTO);
    }
}
