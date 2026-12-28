package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.component.obfuscator.Obfuscator;
import org.microservicemanagement.treetriage.data.authentication.GitHubEmailResponse;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidIdHashException;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidOAuthEmailException;
import org.microservicemanagement.treetriage.repository.ResourceOwnershipRepository;
import org.microservicemanagement.treetriage.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import tools.jackson.core.exc.JacksonIOException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {
    private final ResourceOwnershipRepository resourceOwnershipRepository;
    private final Obfuscator<Long, String> obfuscator;

    public SecurityConfiguration(ResourceOwnershipRepository resourceOwnershipRepository, Obfuscator<Long, String> obfuscator) {
        this.resourceOwnershipRepository = resourceOwnershipRepository;
        this.obfuscator = obfuscator;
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
            ReactiveJwtDecoder jwtDecoder,
            ServerAuthenticationSuccessHandler oAuthLoginSuccessHandler
    ) {
        return security
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchangeSpec -> exchangeSpec
                        .pathMatchers("/api/v1/auth/login", "/login/**", "/oauth2/**").permitAll()
                        .pathMatchers("/api/v1/telemetry/submit").hasRole("DEVELOPER")
                        .pathMatchers("/api/v1/telemetry/all", "/api/v1/telemetry/{id}").hasAnyRole("ORG_ADMIN", "SRE", "ML_ENGINEER", "DEVELOPER", "VIEWER")
                        .pathMatchers("/api/v1/incident/all", "/api/v1/incident/{id}").hasAnyRole("ORG_ADMIN", "SRE", "ML_ENGINEER", "DEVELOPER", "VIEWER")
                        .pathMatchers("/api/v1/models/submit").hasRole("ML_ENGINEER")
                        .pathMatchers("/api/v1/models/all", "/api/v1/models/{id}").hasAnyRole("ORG_ADMIN", "SRE", "ML_ENGINEER")
                        .pathMatchers("/api/v1/models/update/{id}", "/api/v1/models/delete/{id}")
                            .access((monoAuthentication, context) -> monoAuthentication.ofType(JwtAuthenticationToken.class)
                                    .filter(authentication -> authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ML_ENGINEER")))
                                    .map(JwtAuthenticationToken::getToken)
                                    .mapNotNull(Jwt::getSubject).map(Long::valueOf)
                                    .flatMap(userId -> {
                                        try {
                                            Long resourceId = obfuscator.decode(context.getVariables().get("id").toString());
                                            return resourceOwnershipRepository.existsByResourceTypeAndUserIdAndResourceId("treetriage_models", userId, resourceId);
                                        } catch (InvalidIdHashException e) {
                                            return Mono.just(Boolean.FALSE);
                                        }
                                    })
                                    .defaultIfEmpty(Boolean.FALSE)
                                    .map(AuthorizationDecision::new)
                        )
                        .pathMatchers("/api/v1/users/**").hasRole("ORG_ADMIN")
                        .pathMatchers("/api/v1/roles/all", "/api/v1/roles/{id}").hasRole("ORG_ADMIN")
                        .pathMatchers("/api/v1/roleassignment/**").hasRole("ORG_ADMIN")
                        .pathMatchers("/**").hasRole("SUPER_ADMIN")
                        .anyExchange().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2.authenticationSuccessHandler(oAuthLoginSuccessHandler))
                .oauth2ResourceServer(
                        serverSpec -> serverSpec.jwt(
                                jwtSpec -> jwtSpec
                                        .jwtAuthenticationConverter(jwtAuthenticationConverter)
                                        .jwtDecoder(jwtDecoder)
                        )
                )
                .build();
    }

    @Bean(value = "passwordAuthenticationManager")
    public ReactiveAuthenticationManager authenticationManager(ReactiveUserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
        UserDetailsRepositoryReactiveAuthenticationManager manager = new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
        manager.setPasswordEncoder(passwordEncoder);
        return manager;
    }

    @Bean(value = "oAuthAuthenticationManager")
    public ReactiveAuthenticationManager oAuthAuthenticationManager(ReactiveUserDetailsService userDetailsService, WebClient webClient, ReactiveOAuth2AuthorizedClientService clientService) {
        return new ReactiveAuthenticationManager() {
            private Mono<String> getAccessToken(OAuth2AuthenticationToken oAuthAuthentication) {
                return clientService.loadAuthorizedClient(oAuthAuthentication.getAuthorizedClientRegistrationId(), oAuthAuthentication.getPrincipal().getName())
                        .map(authorizedClient -> authorizedClient.getAccessToken().getTokenValue());
            }

            private Mono<String> emailFromGitHubOAuth(OAuth2AuthenticationToken oAuthAuthentication) {
                return getAccessToken(oAuthAuthentication)
                        .flatMapMany(accessToken -> webClient.get().uri("https://api.github.com/user/emails")
                                .headers(headers -> {
                                    headers.setBearerAuth(accessToken);
                                    headers.setAccept(List.of(MediaType.APPLICATION_JSON));
                                    headers.set("X-GitHub-Api-Version", "2022-11-28");
                                })
                                .retrieve()
                                .bodyToFlux(GitHubEmailResponse.class)
                        )
                        .filter(response -> response.primary() && response.verified())
                        .next()
                        .map(GitHubEmailResponse::email);
            }

            private Mono<String> emailFromGoogleOAuth(OAuth2AuthenticationToken oAuthAuthentication) {
                if(oAuthAuthentication.getPrincipal() instanceof OidcUser oidcUser) {
                    String email = oidcUser.getEmail();
                    Boolean verified = oidcUser.getEmailVerified();
                    if(email != null && !email.isBlank() && verified != null && verified) {
                        return Mono.just(email);
                    } else {
                        return Mono.error(new InvalidOAuthEmailException("Email found in OAuth is not valid"));
                    }
                } else {
                    return Mono.error(new InvalidOAuthEmailException("Email found in OAuth is not valid"));
                }
            }

            @Override
            public Mono<Authentication> authenticate(Authentication authentication) {
                OAuth2AuthenticationToken oAuthAuthentication = (OAuth2AuthenticationToken)authentication;
                Mono<String> monoEmail = switch(oAuthAuthentication.getAuthorizedClientRegistrationId()) {
                    case "google" -> emailFromGoogleOAuth(oAuthAuthentication);
                    case "github" -> emailFromGitHubOAuth(oAuthAuthentication);
                    default -> Mono.error(new InvalidOAuthEmailException("OAuth authentication is not actually performed"));
                };
                return monoEmail.flatMap(email -> userDetailsService.findByUsername(email))
                        .map(userDetails -> new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
            }
        };
    }
}
