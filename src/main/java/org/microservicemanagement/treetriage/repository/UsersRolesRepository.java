package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.UsersRoles;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UsersRolesRepository extends ReactiveCrudRepository<UsersRoles, Long> {}
