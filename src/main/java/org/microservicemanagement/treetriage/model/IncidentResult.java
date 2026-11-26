package org.microservicemanagement.treetriage.model;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Data
@NoArgsConstructor
@Table(value = "incident_result")
public class IncidentResult {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    @Setter(value = AccessLevel.PRIVATE)
    private Instant createdAt;

    private Instant timestamp;
    private Long systemTelemetryId;
    private Long decisionTreeId;
    private String classificationResult;

    public IncidentResult(Instant timestamp, Long systemTelemetryId, Long decisionTreeId, String classificationResult) {
        this.timestamp = timestamp;
        this.systemTelemetryId = systemTelemetryId;
        this.decisionTreeId = decisionTreeId;
        this.classificationResult = classificationResult;
    }
}
