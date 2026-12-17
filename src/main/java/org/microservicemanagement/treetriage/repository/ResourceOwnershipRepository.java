package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.ResourceOwnership;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface ResourceOwnershipRepository extends ReactiveCrudRepository<ResourceOwnership, Long> {}
