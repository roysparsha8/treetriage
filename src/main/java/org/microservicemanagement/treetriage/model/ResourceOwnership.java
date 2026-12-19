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
@Table(value = "resource_ownership")
public class ResourceOwnership {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    @Setter(value = AccessLevel.PRIVATE)
    private Instant createdAt;

    private String resourceType;
    private Long userId;
    private Long resourceId;

    public ResourceOwnership(String resourceType, Long userId, Long resourceId) {
        this.resourceType = resourceType;
        this.userId = userId;
        this.resourceId = resourceId;
    }
}
