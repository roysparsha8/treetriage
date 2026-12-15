package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
    @Bean(value = "passwordEncoder")
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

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
                        .pathMatchers("/api/v1/models/**").hasRole("ML_ENGINEER")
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
