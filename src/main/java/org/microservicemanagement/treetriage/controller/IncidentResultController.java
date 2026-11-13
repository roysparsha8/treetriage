package org.microservicemanagement.treetriage.controller;

import org.microservicemanagement.treetriage.dto.incidentresult.IncidentResultResponseDTO;
import org.microservicemanagement.treetriage.service.IncidentResultService;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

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
                        .id(incidentResultResponseDTO.incidentResultId().toString())
                        .event("incident")
                        .data(incidentResultResponseDTO)
                        .build()
        );
    }
}
