package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultPayloadDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultResponseDTO;
import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultUpdateDTO;
import org.microservicemanagement.treetriage.service.IncidentResultService;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/incident")
public class IncidentResultController {
    private final IncidentResultService service;

    public IncidentResultController(IncidentResultService service) {
        this.service = service;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<IncidentResultResponseDTO>> getIncidents(@RequestHeader(value = "Last-Event-ID", required = false) Long lastCheckedId) {
        return service.streamIncidents(lastCheckedId).map(
                incidentResultResponseDTO -> ServerSentEvent.<IncidentResultResponseDTO>builder()
                        .id(incidentResultResponseDTO.id().toString())
                        .event("incident")
                        .data(incidentResultResponseDTO)
                        .build()
        );
    }

    @PostMapping(value = "/submit")
    public Mono<IncidentResultResponseDTO> submitIncidentResult(@Valid @RequestBody IncidentResultPayloadDTO payload) {
        return service.addIncidentResult(payload);
    }

    @DeleteMapping(value = "/delete/{id}")
    public Mono<Void> deleteIncidentResult(@PathVariable @ObfuscateId Long id) {
        return service.removeIncidentResult(id);
    }

    @GetMapping(value = "/{id}")
    public Mono<IncidentResultResponseDTO> readIncidentResult(@PathVariable @ObfuscateId Long id) {
        return service.findIncidentResult(id);
    }

    @GetMapping(value = "/all")
    public Flux<IncidentResultResponseDTO> readAllIncidentResult() {
        return service.findAllIncidentResult();
    }

    @PatchMapping(value = "/update/{id}")
    public Mono<IncidentResultResponseDTO> updateIncidentResult(@PathVariable @ObfuscateId Long id, @RequestBody IncidentResultUpdateDTO update) {
        return service.updateIncidentResult(id, update);
    }
}
