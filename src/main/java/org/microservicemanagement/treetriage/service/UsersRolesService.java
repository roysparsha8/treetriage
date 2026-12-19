package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.dto.users.UsersResponseDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesPayloadDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesResponseDTO;
import org.microservicemanagement.treetriage.dto.usersroles.UsersRolesUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.UsersRolesNotFoundException;
import org.microservicemanagement.treetriage.model.UsersRoles;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UsersRolesService {
    private final UsersRolesRepository repository;

    public UsersRolesService(UsersRolesRepository repository) {
        this.repository = repository;
    }

    private UsersRoles dtoToModel(UsersRolesPayloadDTO payload) {
        return new UsersRoles(
                payload.userId(),
                payload.roleId()
        );
    }

    private UsersRolesResponseDTO createUsersRolesResponseDTO(UsersRoles usersRoles) {
        return new UsersRolesResponseDTO(usersRoles.getId(), usersRoles.getUserId(), usersRoles.getRoleId());
    }

    private void updateUsersRoles(UsersRoles usersRoles, UsersRolesUpdateDTO update) {
        usersRoles.setUserId(update.userId() != null ? update.userId() : usersRoles.getUserId());
        usersRoles.setRoleId(update.roleId() != null ? update.roleId() : usersRoles.getRoleId());
    }

    @Own(resourceType = "users_roles")
    public Mono<UsersRolesResponseDTO> addUsersRoles(UsersRolesPayloadDTO payload) {
        return repository.save(dtoToModel(payload)).map(this::createUsersRolesResponseDTO);
    }

    public Mono<Void> removeUsersRoles(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new UsersRolesNotFoundException("User role mapping with specified id not found")))
                .flatMap(repository::delete);
    }

    public Mono<UsersRolesResponseDTO> findUsersRoles(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new UsersRolesNotFoundException("User role mapping with specified id not found")))
                .map(this::createUsersRolesResponseDTO);
    }

    public Flux<UsersRolesResponseDTO> findAllUsersRoles() {
        return repository.findAll()
                .switchIfEmpty(Mono.error(new UsersRolesNotFoundException("User role mapping with specified id not found")))
                .map(this::createUsersRolesResponseDTO);
    }

    public Mono<UsersRolesResponseDTO> updateUsersRoles(Long id, UsersRolesUpdateDTO update) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new UsersRolesNotFoundException("User role mapping with specified id not found")))
                .flatMap(usersRoles -> {
                    updateUsersRoles(usersRoles, update);
                    return repository.save(usersRoles);
                })
                .map(this::createUsersRolesResponseDTO);
    }
}
