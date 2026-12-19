package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.UsersRoles;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface UsersRolesRepository extends ReactiveCrudRepository<UsersRoles, Long> {
    Flux<UsersRoles> findAllByUserId(Long userId);
}
