package org.microservicemanagement.treetriage.model;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@Table(value = "roles")
public class Roles {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    private String roleName;

    public Roles(String roleName) {
        this.roleName = roleName;
    }
}
