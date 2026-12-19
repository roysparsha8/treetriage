package org.microservicemanagement.treetriage.service;

import org.microservicemanagement.treetriage.annotation.Own;
import org.microservicemanagement.treetriage.dto.ResponseDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsPayloadDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsResponseDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsUpdateDTO;
import org.microservicemanagement.treetriage.exception.serviceexception.TreetriageModelsNotFoundException;
import org.microservicemanagement.treetriage.model.TreetriageModels;
import org.microservicemanagement.treetriage.repository.TreetriageModelsRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class TreetriageModelsService {
    private final TreetriageModelsRepository repository;

    public TreetriageModelsService(TreetriageModelsRepository repository) {
        this.repository = repository;
    }

    private TreetriageModels dtoToModel(TreetriageModelsPayloadDTO payload) {
        return new TreetriageModels(
                payload.modelName(),
                payload.modelUrl()
        );
    }

    private TreetriageModelsResponseDTO createTreetriageModelsResponseDTO(TreetriageModels treetriageModels) {
        return new TreetriageModelsResponseDTO(
                treetriageModels.getId(),
                treetriageModels.getModelName()
        );
    }

    private void updateTreetriageModels(TreetriageModels treetriageModels, TreetriageModelsUpdateDTO update) {
        treetriageModels.setModelName(update.modelName() != null ? update.modelName() : treetriageModels.getModelName());
        treetriageModels.setModelUrl(update.modelUrl() != null ? update.modelUrl() : treetriageModels.getModelUrl());
    }

    @Own(resourceType = "treetriage_models")
    public Mono<TreetriageModelsResponseDTO> addTreetriageModels(TreetriageModelsPayloadDTO payload) {
        return repository.save(dtoToModel(payload)).map(this::createTreetriageModelsResponseDTO);
    }

    public Mono<TreetriageModelsResponseDTO> findTreetriageModels(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new TreetriageModelsNotFoundException("Treetriage Model not found")))
                .map(this::createTreetriageModelsResponseDTO);
    }

    public Flux<TreetriageModelsResponseDTO> findAllTreetriageModels() {
        return repository.findAll()
                .switchIfEmpty(Mono.error(new TreetriageModelsNotFoundException("Treetriage model not found")))
                .map(this::createTreetriageModelsResponseDTO);
    }

    public Mono<Void> removeTreetriageModels(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new TreetriageModelsNotFoundException("Treetriage Model not found")))
                .flatMap(repository::delete);
    }

    public Mono<TreetriageModelsResponseDTO> updateTreetriageModels(Long id, TreetriageModelsUpdateDTO update) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new TreetriageModelsNotFoundException("Treetriage Model not found")))
                .map(treetriageModels -> {
                    updateTreetriageModels(treetriageModels, update);
                    return treetriageModels;
                })
                .flatMap(repository::save)
                .map(this::createTreetriageModelsResponseDTO);
    }
}
