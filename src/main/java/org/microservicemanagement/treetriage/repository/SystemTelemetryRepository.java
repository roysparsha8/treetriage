package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.SystemTelemetry;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemTelemetryRepository extends ReactiveCrudRepository<SystemTelemetry, Long> {}

