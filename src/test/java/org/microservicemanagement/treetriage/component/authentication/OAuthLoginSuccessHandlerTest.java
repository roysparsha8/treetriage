package org.microservicemanagement.treetriage.component.authentication;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.serviceexception.OAuthLoginSuccessHandlerException;
import org.microservicemanagement.treetriage.model.Roles;
import org.microservicemanagement.treetriage.model.Users;
import org.microservicemanagement.treetriage.model.UsersRoles;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OAuthLoginSuccessHandlerTest {

    @Test
    void onAuthenticationSuccessSetsCookieAndNoContent() {
        ReactiveAuthenticationManager authManager = mock(ReactiveAuthenticationManager.class);
        UsersRepository usersRepo = mock(UsersRepository.class);
        RolesRepository rolesRepo = mock(RolesRepository.class);
        UsersRolesRepository usersRolesRepo = mock(UsersRolesRepository.class);
        KmsJwtEncoder jwtEncoder = mock(KmsJwtEncoder.class);

        OAuthLoginSuccessHandler handler = new OAuthLoginSuccessHandler(
                authManager, usersRepo, rolesRepo, usersRolesRepo, jwtEncoder
        );

        User principal = (User) User.withUsername("alice@example.com").password("pw").authorities("ROLE_DEVELOPER").build();
        Authentication inputAuth = new UsernamePasswordAuthenticationToken("alice@example.com", "pw");
        Authentication checkedAuth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        Users user = new Users("alice@example.com", "hash", true);
        ReflectionTestUtils.setField(user, "id", 5L);
        Roles role = new Roles("ROLE_DEVELOPER");
        ReflectionTestUtils.setField(role, "id", 2L);

        when(authManager.authenticate(inputAuth)).thenReturn(Mono.just(checkedAuth));
        when(usersRepo.findByEmail("alice@example.com")).thenReturn(Mono.just(user));
        when(usersRolesRepo.findAllByUserId(5L)).thenReturn(Flux.just(new UsersRoles(5L, 2L)));
        when(rolesRepo.findById(2L)).thenReturn(Mono.just(role));
        when(jwtEncoder.encode(5L, List.of("DEVELOPER"))).thenReturn(Mono.just("jwt-token-val"));

        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/login/oauth2/code/google"));
        WebFilterExchange webFilterExchange = new WebFilterExchange(exchange, e -> Mono.empty());

        handler.onAuthenticationSuccess(webFilterExchange, inputAuth).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(exchange.getResponse().getCookies().getFirst("access_token")).isNotNull();
        assertThat(exchange.getResponse().getCookies().getFirst("access_token").getValue()).isEqualTo("jwt-token-val");
    }

    @Test
    void onAuthenticationSuccessThrowsOnNonUserDetailsOrMissingUser() {
        ReactiveAuthenticationManager authManager = mock(ReactiveAuthenticationManager.class);
        UsersRepository usersRepo = mock(UsersRepository.class);
        RolesRepository rolesRepo = mock(RolesRepository.class);
        UsersRolesRepository usersRolesRepo = mock(UsersRolesRepository.class);
        KmsJwtEncoder jwtEncoder = mock(KmsJwtEncoder.class);

        OAuthLoginSuccessHandler handler = new OAuthLoginSuccessHandler(
                authManager, usersRepo, rolesRepo, usersRolesRepo, jwtEncoder
        );

        Authentication inputAuth = new UsernamePasswordAuthenticationToken("x", "y");
        when(authManager.authenticate(any())).thenReturn(Mono.just(inputAuth));

        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/login"));
        WebFilterExchange webFilterExchange = new WebFilterExchange(exchange, e -> Mono.empty());

        assertThatThrownBy(() -> handler.onAuthenticationSuccess(webFilterExchange, inputAuth).block())
                .isInstanceOf(OAuthLoginSuccessHandlerException.class);

        User principal = (User) User.withUsername("missing@example.com").password("pw").authorities("ROLE_VIEWER").build();
        when(authManager.authenticate(any())).thenReturn(Mono.just(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())));
        when(usersRepo.findByEmail("missing@example.com")).thenReturn(Mono.empty());

        assertThatThrownBy(() -> handler.onAuthenticationSuccess(webFilterExchange, inputAuth).block())
                .isInstanceOf(OAuthLoginSuccessHandlerException.class);
    }
}
