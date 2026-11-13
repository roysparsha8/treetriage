package org.microservicemanagement.treetriage.model;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Data
@NoArgsConstructor
@Table(value = "users")
public class Users {
    @Id
    @Setter(value = AccessLevel.PRIVATE)
    private Long id;

    private String email;
    private String passwordHash;
    private boolean active;

    public Users(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Users(String email, String passwordHash, boolean active) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.active = active;
    }

}
