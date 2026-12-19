package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.IncidentResult;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface IncidentResultRepository extends ReactiveCrudRepository<IncidentResult, Long> {
    @Query(value = "select * from incident_result where id > :lastId order by id asc limit :rowCount")
    Flux<IncidentResult> findLastIncidentResults(Long lastId, int rowCount);
}
