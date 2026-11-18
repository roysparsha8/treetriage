package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.annotation.ObfuscateId;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryUpdateDTO;
import org.microservicemanagement.treetriage.service.SystemTelemetryService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/telemetry")
public class SystemTelemetryController {
    private final SystemTelemetryService service;

    public SystemTelemetryController(SystemTelemetryService service) {
        this.service = service;
    }

    @PostMapping(value = "/submit")
    public Mono<TelemetryResponseDTO> submitTelemetry(@Valid @RequestBody TelemetryPayloadDTO telemetryPayloadDTO) {
        return service.addSystemTelemetry(telemetryPayloadDTO);
    }

    @DeleteMapping(value = "/delete/{id}")
    public Mono<Void> deleteTelemetry(@PathVariable @ObfuscateId Long id) {
        return service.removeSystemTelemetry(id);
    }

    @GetMapping(value = "/{id}")
    public Mono<TelemetryResponseDTO> readTelemetry(@PathVariable @ObfuscateId Long id) {
        return service.findSystemTelemetry(id);
    }

    @GetMapping(value = "/all")
    public Flux<TelemetryResponseDTO> readAllTelemetry() {
        return service.findAllSystemTelemetry();
    }

    @PatchMapping(value = "/update/{id}")
    public Mono<TelemetryResponseDTO> updateTelemetry(@PathVariable @ObfuscateId Long id, @RequestBody TelemetryUpdateDTO update) {
        return service.updateSystemTelemetry(id, update);
    }
}
