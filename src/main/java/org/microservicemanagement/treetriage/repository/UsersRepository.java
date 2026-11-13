package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.Users;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface UsersRepository extends ReactiveCrudRepository<Users, Long> {}
