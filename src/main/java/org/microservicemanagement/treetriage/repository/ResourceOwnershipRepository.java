package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.ResourceOwnership;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface ResourceOwnershipRepository extends ReactiveCrudRepository<ResourceOwnership, Long> {
    @Query(value = "select resource_id from resource_ownership where resource_type = :resourceType and user_id = :userId")
    Flux<Long> findResourceIdByResourceTypeAndUserId(String resourceType, Long userId);
}
