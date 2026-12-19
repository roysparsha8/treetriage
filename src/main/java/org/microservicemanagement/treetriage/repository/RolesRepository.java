package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.Roles;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolesRepository extends ReactiveCrudRepository<Roles, Long> {}
