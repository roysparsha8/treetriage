package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.Users;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface UsersRepository extends ReactiveCrudRepository<Users, Long> {
    Mono<Users> findByEmail(String email) {
        return null;
    }
}
