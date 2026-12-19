package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.data.authentication.UserJwtPayload;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.microservicemanagement.treetriage.exception.serviceexception.ObjectMapperException;
import org.microservicemanagement.treetriage.repository.ResourceOwnershipRepository;
import org.microservicemanagement.treetriage.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;
import tools.jackson.core.exc.JacksonIOException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.ObjectMapper;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
    private final ResourceOwnershipRepository resourceOwnershipRepository;
    private final ObjectMapper objectMapper;

    public SecurityConfiguration(ResourceOwnershipRepository resourceOwnershipRepository, ObjectMapper objectMapper) {
        this.resourceOwnershipRepository = resourceOwnershipRepository;
        this.objectMapper = objectMapper;
    }

    @Bean(value = "passwordEncoder")
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Access request first reaches the oauth2 server which authenticates the request and creates the authentication token. Exactly, after
    // that the request passes through authorize exchange method.
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity security,
            Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter,
            ReactiveJwtDecoder jwtDecoder
    ) {
        return security
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchangeSpec -> exchangeSpec
                        .pathMatchers("/api/v1/telemetry/submit").hasRole("DEVELOPER")
                        .pathMatchers("/api/v1/telemetry/{id:\\d+}", "/api/v1/telemetry/all").hasAnyRole("ORG_ADMIN", "SRE", "ML_ENGINEER", "DEVELOPER", "VIEWER")
                        .pathMatchers("/api/v1/incident/{id:\\d+}", "/api/v1/incident/all").hasAnyRole("ORG_ADMIN", "SRE", "ML_ENGINEER", "DEVELOPER", "VIEWER")
                        .pathMatchers("/api/v1/models/{id:\\d+}", "/api/v1/models/all").hasAnyRole("ORG_ADMIN", "SRE", "ML_ENGINEER")
                        .pathMatchers("/api/v1/models/submit").hasRole("ML_ENGINEER")
                        .pathMatchers("/api/v1/models/update/{id}", "/api/v1/models/delete/{id}")
                            .access((monoAuthentication, context) -> monoAuthentication.ofType(JwtAuthenticationToken.class)
                                    .switchIfEmpty(Mono.error(new InvalidJwtTokenException("JWT token not found")))
                                    .map(JwtAuthenticationToken::getToken)
                                    .map(token -> {
                                        try {
                                            UserJwtPayload payload = objectMapper.readValue(token.getClaims().toString(), UserJwtPayload.class);
                                            return Long.valueOf(payload.sub());
                                        }
                                        catch(JacksonIOException e) {
                                            throw new ObjectMapperException("Error in decoding jwt token");
                                        }
                                        catch(StreamReadException | DatabindException e) {
                                            throw new InvalidJwtTokenException("Jwt token is invalid");
                                        }
                                    })
                                    .flatMap(userId -> resourceOwnershipRepository.findResourceIdByResourceTypeAndUserId("treetriage_models", userId)
                                            .any(resourceId -> resourceId.equals(Long.valueOf(context.getVariables().get("id").toString())))
                                            .map(AuthorizationDecision::new)
                                    )
                        )
                        .pathMatchers("/api/v1/users/**").hasRole("ORG_ADMIN")
                        .pathMatchers("/api/v1/roles/{id:\\d+}", "/api/v1/roles/all").hasRole("ORG_ADMIN")
                        .pathMatchers("/api/v1/roleassignment/**").hasRole("ORG_ADMIN")
                        .pathMatchers("/**").hasRole("SUPER_ADMIN")
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(
                        serverSpec -> serverSpec.jwt(
                                jwtSpec -> jwtSpec
                                        .jwtAuthenticationConverter(jwtAuthenticationConverter)
                                        .jwtDecoder(jwtDecoder)
                        )
                )
                .build();
    }

    @Bean
    public ReactiveAuthenticationManager authenticationManager(CustomUserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        UserDetailsRepositoryReactiveAuthenticationManager manager = new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        manager.setPasswordEncoder(passwordEncoder);
        return manager;
    }
}
