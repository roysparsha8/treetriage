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
@Table(value = "treetriage_models")
public class TreetriageModels {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    @Setter(value = AccessLevel.PRIVATE)
    private Instant createdAt;

    private String modelName;
    private String modelUrl;

    public TreetriageModels(String modelName, String modelUrl) {
        this.modelName = modelName;
        this.modelUrl = modelUrl;
    }
}
