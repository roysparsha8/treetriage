package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.SecurityKey;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface SecurityKeyRepository extends ReactiveCrudRepository<SecurityKey, Long> {
    @Query(value = "select kid from security_key limit 1")
    Mono<String> getActiveKey();
}
