package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.repository.TreetriageModelsRepository;
import org.springframework.stereotype.Service;

@Service
public class TreetriageModelsService {
    private final TreetriageModelsRepository repository;

    public TreetriageModelsService(TreetriageModelsRepository repository) {
        this.repository = repository;
    }


}
