package org.microservicemanagement.treetriage.model;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.microservicemanagement.treetriage.enums.ClassificationResult;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import tools.jackson.databind.JsonNode;

import java.time.Instant;

@Data
@NoArgsConstructor
@Table(value = "incident_result")
public class IncidentResult {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    @Setter(value = AccessLevel.PRIVATE)
    private Instant created_at;

    private Instant timestamp;
    private Long systemTelemetryId;
    private Long decisionGraphId;
    private ClassificationResult classificationResult;
    private JsonNode decisionGraphPath;

    public IncidentResult(Instant timestamp, Long systemTelemetryId, Long decisionGraphId, ClassificationResult classificationResult, JsonNode decisionGraphPath) {
        this.timestamp = timestamp;
        this.systemTelemetryId = systemTelemetryId;
        this.decisionGraphId = decisionGraphId;
        this.classificationResult = classificationResult;
        this.decisionGraphPath = decisionGraphPath;
    }
}
