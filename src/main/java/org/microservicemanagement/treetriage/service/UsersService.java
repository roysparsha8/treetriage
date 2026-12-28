package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.dto.users.UsersPayloadDTO;
import org.microservicemanagement.treetriage.dto.users.UsersResponseDTO;
import org.microservicemanagement.treetriage.dto.users.UsersUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.UsersNotFoundException;
import org.microservicemanagement.treetriage.model.Users;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.function.Function;

@Service
public class UsersService {
    private final UsersRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsersService(UsersRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    private Mono<Users> dtoToModel(UsersPayloadDTO payload) {
        return Mono.fromCallable(() -> {
            if(payload.active() != null) {
                return new Users(payload.email(), passwordEncoder.encode(payload.password()), payload.active());
            } else {
                return new Users(payload.email(), passwordEncoder.encode(payload.password()));
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private UsersResponseDTO createUsersResponseDTO(Users users) {
        return new UsersResponseDTO(users.getId(), users.getEmail(), users.getActive());
    }

    private void updateUsers(Users users, UsersUpdateDTO securedUpdate) {
        users.setEmail(securedUpdate.email() != null ? securedUpdate.email() : users.getEmail());
        users.setPasswordHash(securedUpdate.password() != null ? securedUpdate.password() : users.getPasswordHash());
        users.setActive(securedUpdate.active() != null ? securedUpdate.active() : users.getActive());
    }

    private Mono<UsersUpdateDTO> secureUpdate(UsersUpdateDTO update) {
        return Mono.fromCallable(() -> new UsersUpdateDTO(update.email(), passwordEncoder.encode(update.password()), update.active()))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Own(resourceType = "users")
    public Mono<UsersResponseDTO> addUsers(UsersPayloadDTO payload) {
        return dtoToModel(payload).flatMap(repository::save).map(this::createUsersResponseDTO);
    }

    public Mono<Void> removeUsers(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new UsersNotFoundException("User with specified id not found")))
                .flatMap(repository::delete);
    }

    public Mono<UsersResponseDTO> findUsers(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new UsersNotFoundException("User with specified id not found")))
                .map(this::createUsersResponseDTO);
    }

    public Flux<UsersResponseDTO> findAllUsers() {
        return repository.findAll()
                .switchIfEmpty(Mono.error(new UsersNotFoundException("User with specified id not found")))
                .map(this::createUsersResponseDTO);
    }

    public Mono<UsersResponseDTO> updateUsers(Long id, UsersUpdateDTO update) {
        Function<UsersUpdateDTO, Mono<UsersResponseDTO>> usersUpdater = securedUpdate ->
             repository.findById(id)
                    .switchIfEmpty(Mono.error(new UsersNotFoundException("User with specified id not found")))
                     .flatMap(users -> {
                         updateUsers(users, securedUpdate);
                         return repository.save(users);
                     })
                    .map(this::createUsersResponseDTO);
        if(update.password() != null) {
            return secureUpdate(update).flatMap(usersUpdater);
        } else {
            return usersUpdater.apply(update);
        }
    }
}
