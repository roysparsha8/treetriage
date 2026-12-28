package org.microservicemanagement.treetriage.service;

import org.jspecify.annotations.NonNull;
import org.microservicemanagement.treetriage.model.Roles;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CustomUserDetailsService implements ReactiveUserDetailsService {
    private final UsersRepository usersRepository;
    private final UsersRolesRepository usersRolesRepository;
    private final RolesRepository rolesRepository;

    public CustomUserDetailsService(UsersRepository usersRepository, UsersRolesRepository usersRolesRepository, RolesRepository rolesRepository) {
        this.usersRepository = usersRepository;
        this.usersRolesRepository = usersRolesRepository;
        this.rolesRepository = rolesRepository;
    }

    @Override
    public Mono<UserDetails> findByUsername(@NonNull String email) {
        return usersRepository.findByEmail(email)
                .flatMap(users -> usersRolesRepository.findAllByUserId(users.getId())
                        .flatMap(usersRoles -> rolesRepository.findById(usersRoles.getRoleId()).map(Roles::getRoleName))
                        .collectList()
                        .map(rolesList -> User
                                .withUsername(users.getEmail())
                                .password(users.getPasswordHash())
                                .disabled(!users.getActive())
                                .authorities(rolesList.toArray(String[]::new))
                                .build()
                        )
                );
    }
}
