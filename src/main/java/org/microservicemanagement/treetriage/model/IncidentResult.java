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
    private Long decisionTreeId;
    private ClassificationResult classificationResult;
    private JsonNode decisionTreePath;

    public IncidentResult(Instant timestamp, Long systemTelemetryId, Long decisionTreeId, ClassificationResult classificationResult, JsonNode decisionTreePath) {
        this.timestamp = timestamp;
        this.systemTelemetryId = systemTelemetryId;
        this.decisionTreeId = decisionTreeId;
        this.classificationResult = classificationResult;
        this.decisionTreePath = decisionTreePath;
    }
}
