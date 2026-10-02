package org.microservicemanagement.treetriage.utils;

import org.microservicemanagement.treetriage.dto.TelemetryResponseDTO;
import org.microservicemanagement.treetriage.model.SystemTelemetry;

public class ResponseDTOGenerator {
    private ResponseDTOGenerator() {}

    public static TelemetryResponseDTO createTelemetryResponseDTO(SystemTelemetry systemTelemetry) {
        return new TelemetryResponseDTO(systemTelemetry.getId(), systemTelemetry.getTimestamp());
    }
}
