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
@Table(value = "security_key")
public class SecurityKey {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    private String kid;

    @Setter(value = AccessLevel.PRIVATE)
    private Instant createdAt;

    private String status;

    public SecurityKey(String kid, String status) {
        this.kid = kid;
        this.status = status;
    }
}
