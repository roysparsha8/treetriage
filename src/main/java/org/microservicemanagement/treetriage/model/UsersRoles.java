package org.microservicemanagement.treetriage.model;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@Table(value = "users_roles")
public class UsersRoles {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    private Long userId;
    private Long roleId;

    public UsersRoles(Long userId, Long roleId) {
        this.userId = userId;
        this.roleId = roleId;
    }
}
