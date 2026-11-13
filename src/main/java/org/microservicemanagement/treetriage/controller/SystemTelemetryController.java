package org.microservicemanagement.treetriage.controller;

import jakarta.validation.Valid;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryPayloadDTO;
import org.microservicemanagement.treetriage.dto.systemtelemetry.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.service.SystemTelemetryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/v1/telemetry")
public class SystemTelemetryController {
    private final SystemTelemetryService systemTelemetryService;

    public SystemTelemetryController(SystemTelemetryService systemTelemetryService) {
        this.systemTelemetryService = systemTelemetryService;
    }

    @PostMapping(value = "/submit")
    public Mono<TelemetryResponseDTO> submitTelemetry(@Valid @RequestBody TelemetryPayloadDTO telemetryPayloadDTO) {
        return systemTelemetryService.addSystemTelemetry(telemetryPayloadDTO);
    }

}
