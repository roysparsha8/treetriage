package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.data.services.ServiceIdentifier;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface SystemTelemetryRepository extends ReactiveCrudRepository<SystemTelemetry, Long> {
    @Query(value = "select service_id, environment from system_telemetry where id = :systemTelemetryId")
    Mono<ServiceIdentifier> findServiceIdentifier(Long systemTelemetryId);
}

