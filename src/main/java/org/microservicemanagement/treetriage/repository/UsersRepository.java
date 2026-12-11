package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.Users;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UsersRepository extends ReactiveCrudRepository<Users, Long> {
    Mono<Users> findByEmail(String email);
}
