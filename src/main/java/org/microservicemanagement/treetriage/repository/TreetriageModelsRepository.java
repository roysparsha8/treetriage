package org.microservicemanagement.treetriage.repository;

import org.microservicemanagement.treetriage.model.TreetriageModels;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TreetriageModelsRepository extends ReactiveCrudRepository<TreetriageModels, Long> {}