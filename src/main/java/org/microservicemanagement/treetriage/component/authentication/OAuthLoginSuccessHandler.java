package org.microservicemanagement.treetriage.component.authentication;

import org.microservicemanagement.treetriage.exception.serviceexception.OAuthLoginSuccessHandlerException;
import org.microservicemanagement.treetriage.repository.RolesRepository;
import org.microservicemanagement.treetriage.repository.UsersRepository;
import org.microservicemanagement.treetriage.repository.UsersRolesRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;


@Component
public class OAuthLoginSuccessHandler implements ServerAuthenticationSuccessHandler {
    private final ReactiveAuthenticationManager authenticationManager;
    private final UsersRepository usersRepository;
    private final RolesRepository rolesRepository;
    private final UsersRolesRepository usersRolesRepository;
    private final KmsJwtEncoder jwtEncoder;

    public OAuthLoginSuccessHandler(
            @Qualifier(value = "oAuthAuthenticationManager") ReactiveAuthenticationManager authenticationManager,
            UsersRepository usersRepository,
            RolesRepository rolesRepository,
            UsersRolesRepository usersRolesRepository,
            KmsJwtEncoder jwtEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.usersRepository = usersRepository;
        this.rolesRepository = rolesRepository;
        this.usersRolesRepository = usersRolesRepository;
        this.jwtEncoder = jwtEncoder;
    }

    @Override
    public Mono<Void> onAuthenticationSuccess(WebFilterExchange exchange, Authentication authentication) {
        ServerHttpResponse response = exchange.getExchange().getResponse();
        return authenticationManager.authenticate(authentication)
                .map(checkedAuthentication -> {
                    if(checkedAuthentication.getPrincipal() instanceof UserDetails userDetails) {
                        return userDetails.getUsername();
                    } else {
                        throw new OAuthLoginSuccessHandlerException("Error in oauth login success handler");
                    }
                })
                .flatMap(usersRepository::findByEmail)
                .switchIfEmpty(Mono.error(new OAuthLoginSuccessHandlerException("User with the email not found")))
                .flatMap(users -> usersRolesRepository.findAllByUserId(users.getId())
                        .flatMap(usersRoles -> rolesRepository.findById(usersRoles.getRoleId()))
                        .map(roles -> roles.getRoleName().substring(5))
                        .collectList()
                        .flatMap(rolesList -> jwtEncoder.encode(users.getId(), rolesList))
                )
                .flatMap(jwtString -> {
                    ResponseCookie cookie = ResponseCookie.from("access_token", jwtString)
                            .httpOnly(true).secure(true)
                            .sameSite("Lax")
                            .path("/")
                            .maxAge(Duration.ofDays(366L))
                            .build();
                    response.addCookie(cookie);
                    response.setStatusCode(HttpStatus.NO_CONTENT);
                    return response.setComplete();
                });
    }

}
