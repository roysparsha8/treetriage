package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsPayloadDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsResponseDTO;
import org.microservicemanagement.treetriage.dto.treetriagemodels.TreetriageModelsUpdateDTO;
import org.microservicemanagement.treetriage.service.TreetriageModelsService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/models")
public class TreetriageModelsController {
    private final TreetriageModelsService service;

    public TreetriageModelsController(TreetriageModelsService service) {
        this.service = service;
    }

    @PostMapping(value = "/submit")
    public Mono<TreetriageModelsResponseDTO> submitTreetriageModels(@Valid @RequestBody TreetriageModelsPayloadDTO payload) {
        return service.addTreetriageModels(payload);
    }

    @DeleteMapping(value = "/delete/{id}")
    public Mono<Void> deleteTreetriageModels(@PathVariable @ObfuscateId Long id) {
        return service.removeTreetriageModels(id);
    }

    @GetMapping(value = "/{id}")
    public Mono<TreetriageModelsResponseDTO> readTreetriageModels(@PathVariable @ObfuscateId Long id) {
        return service.findTreetriageModels(id);
    }

    @GetMapping(value = "/all")
    public Flux<TreetriageModelsResponseDTO> readAllTreetriageModels() {
        return service.findAllTreetriageModels();
    }

    @PatchMapping(value = "/update/{id}")
    public Mono<TreetriageModelsResponseDTO> updateTreetriageModels(@PathVariable @ObfuscateId Long id, @RequestBody TreetriageModelsUpdateDTO update) {
        return service.updateTreetriageModels(id, update);
    }
}
