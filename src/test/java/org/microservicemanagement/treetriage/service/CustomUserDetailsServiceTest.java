package org.microservicemanagement.treetriage.service;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.model.Roles;
import org.microservicemanagement.treetriage.model.Users;
import org.microservicemanagement.treetriage.model.UsersRoles;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Test
    void findByUsernameLoadsUserAndAuthorities() {
        UsersRepository usersRepo = mock(UsersRepository.class);
        UsersRolesRepository usersRolesRepo = mock(UsersRolesRepository.class);
        RolesRepository rolesRepo = mock(RolesRepository.class);

        CustomUserDetailsService service = new CustomUserDetailsService(usersRepo, usersRolesRepo, rolesRepo);

        Users user = new Users("bob@example.com", "hashed", true);
        ReflectionTestUtils.setField(user, "id", 10L);
        Roles r1 = new Roles("ROLE_DEVELOPER");
        ReflectionTestUtils.setField(r1, "id", 1L);
        Roles r2 = new Roles("ROLE_SRE");
        ReflectionTestUtils.setField(r2, "id", 2L);

        when(usersRepo.findByEmail("bob@example.com")).thenReturn(Mono.just(user));
        when(usersRolesRepo.findAllByUserId(10L)).thenReturn(Flux.just(new UsersRoles(10L, 1L), new UsersRoles(10L, 2L)));
        when(rolesRepo.findById(1L)).thenReturn(Mono.just(r1));
        when(rolesRepo.findById(2L)).thenReturn(Mono.just(r2));

        UserDetails details = service.findByUsername("bob@example.com").block();
        assertThat(details).isNotNull();
        assertThat(details.getUsername()).isEqualTo("bob@example.com");
        assertThat(details.getPassword()).isEqualTo("hashed");
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities()).extracting("authority")
                .containsExactlyInAnyOrder("ROLE_DEVELOPER", "ROLE_SRE");

        // Disabled user
        user.setActive(false);
        UserDetails disabledDetails = service.findByUsername("bob@example.com").block();
        assertThat(disabledDetails.isEnabled()).isFalse();

        // Missing user
        when(usersRepo.findByEmail("none@example.com")).thenReturn(Mono.empty());
        assertThat(service.findByUsername("none@example.com").block()).isNull();
    }
}
