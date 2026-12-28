package org.microservicemanagement.treetriage.config;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.component.obfuscator.IdObfuscator;
import org.microservicemanagement.treetriage.data.authentication.GitHubEmailResponse;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidOAuthEmailException;
import org.microservicemanagement.treetriage.repository.ResourceOwnershipRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.ReactiveOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.authorization.AuthorizationWebFilter;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.WebFilter;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityConfigurationTest {

    @Test
    void passwordEncoderAndManagersAndFilterChainWork() {
        ResourceOwnershipRepository ownershipRepo = mock(ResourceOwnershipRepository.class);
        IdObfuscator obfuscator = new IdObfuscator("23Ma#_ps$,xH", 12);
        SecurityConfiguration config = new SecurityConfiguration(ownershipRepo, obfuscator);

        PasswordEncoder encoder = config.passwordEncoder();
        String hash = encoder.encode("pw");
        assertThat(encoder.matches("pw", hash)).isTrue();

        ReactiveUserDetailsService uds = mock(ReactiveUserDetailsService.class);
        assertThat(config.authenticationManager(uds, encoder)).isNotNull();

        ServerHttpSecurity http = ServerHttpSecurity.http();
        // Configure clientRegistrationRepository so oauth2Login() builds cleanly
        ClientRegistration reg = ClientRegistration.withRegistrationId("google")
                .clientId("cid")
                .clientSecret("csec")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
                .tokenUri("https://oauth2.googleapis.com/token")
                .build();
        ReactiveClientRegistrationRepository clientRegRepo = new InMemoryReactiveClientRegistrationRepository(reg);

        Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtConv =
                new ReactiveJwtAuthenticationConverterAdapterConfiguration().jwtAuthenticationConverter();
        ReactiveJwtDecoder jwtDecoder = mock(ReactiveJwtDecoder.class);
        ServerAuthenticationSuccessHandler successHandler = mock(ServerAuthenticationSuccessHandler.class);

        SecurityWebFilterChain chain = config.securityWebFilterChain(
                http.oauth2Login(o -> o.clientRegistrationRepository(clientRegRepo)),
                jwtConv,
                jwtDecoder,
                successHandler
        );
        assertThat(chain).isNotNull();

        // Exercise model ownership authorization rule via AuthorizationWebFilter
        WebFilter authzFilter = chain.getWebFilters()
                .filter(f -> f instanceof AuthorizationWebFilter)
                .blockFirst();
        assertThat(authzFilter).isNotNull();

        String encodedModelId;
        try {
            encodedModelId = obfuscator.encode(42L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        when(ownershipRepo.existsByResourceTypeAndUserIdAndResourceId("treetriage_models", 7L, 42L))
                .thenReturn(Mono.just(true));

        Jwt jwt = Jwt.withTokenValue("tok").header("alg", "RS256").subject("7").build();
        JwtAuthenticationToken mlAuth = new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_ML_ENGINEER")));

        MockServerWebExchange okExchange = MockServerWebExchange.from(
                MockServerHttpRequest.patch("/api/v1/models/update/" + encodedModelId)
        );
        authzFilter.filter(okExchange, ex -> Mono.empty())
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(mlAuth))
                .block();

        MockServerWebExchange badIdExchange = MockServerWebExchange.from(
                MockServerHttpRequest.delete("/api/v1/models/delete/invalid-hash")
        );
        assertThatThrownBy(() -> authzFilter.filter(badIdExchange, ex -> Mono.empty())
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(mlAuth))
                .block()
        ).isInstanceOf(RuntimeException.class);
    }

    @Test
    void oAuthAuthenticationManagerHandlesGoogleGitHubAndErrors() {
        ResourceOwnershipRepository ownershipRepo = mock(ResourceOwnershipRepository.class);
        SecurityConfiguration config = new SecurityConfiguration(ownershipRepo, new IdObfuscator("23Ma#_ps$,xH", 12));

        ReactiveUserDetailsService uds = mock(ReactiveUserDetailsService.class);
        UserDetails userDetails = User.withUsername("dev@example.com").password("h").authorities("ROLE_DEVELOPER").build();
        when(uds.findByUsername("dev@example.com")).thenReturn(Mono.just(userDetails));

        ReactiveOAuth2AuthorizedClientService clientService = mock(ReactiveOAuth2AuthorizedClientService.class);
        OAuth2AuthorizedClient authorizedClient = mock(OAuth2AuthorizedClient.class);
        when(authorizedClient.getAccessToken()).thenReturn(
                new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "gh-token", Instant.now(), Instant.now().plusSeconds(60))
        );
        when(clientService.loadAuthorizedClient("github", "gh-user")).thenReturn(Mono.just(authorizedClient));

        ExchangeFunction exchangeFunction = request -> Mono.just(
                ClientResponse.create(HttpStatus.OK)
                        .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .body("[{\"email\":\"secondary@example.com\",\"primary\":false,\"verified\":true,\"visibility\":\"public\"},"
                                + "{\"email\":\"dev@example.com\",\"primary\":true,\"verified\":true,\"visibility\":\"public\"}]")
                        .build()
        );
        WebClient webClient = WebClient.builder().exchangeFunction(exchangeFunction).build();

        ReactiveAuthenticationManager manager = config.oAuthAuthenticationManager(uds, webClient, clientService);

        // Google OIDC valid
        OidcUser oidcUser = mock(OidcUser.class);
        when(oidcUser.getEmail()).thenReturn("dev@example.com");
        when(oidcUser.getEmailVerified()).thenReturn(true);
        Authentication googleAuth = manager.authenticate(new OAuth2AuthenticationToken(oidcUser, List.of(), "google")).block();
        assertThat(googleAuth.getPrincipal()).isEqualTo(userDetails);

        // Google unverified email -> error
        when(oidcUser.getEmailVerified()).thenReturn(false);
        assertThatThrownBy(() -> manager.authenticate(new OAuth2AuthenticationToken(oidcUser, List.of(), "google")).block())
                .isInstanceOf(InvalidOAuthEmailException.class);

        // Google non-OidcUser -> error
        OAuth2User nonOidc = mock(OAuth2User.class);
        assertThatThrownBy(() -> manager.authenticate(new OAuth2AuthenticationToken(nonOidc, List.of(), "google")).block())
                .isInstanceOf(InvalidOAuthEmailException.class);

        // GitHub valid
        OAuth2User ghPrincipal = mock(OAuth2User.class);
        when(ghPrincipal.getName()).thenReturn("gh-user");
        Authentication ghAuth = manager.authenticate(new OAuth2AuthenticationToken(ghPrincipal, List.of(), "github")).block();
        assertThat(ghAuth.getPrincipal()).isEqualTo(userDetails);

        // Unsupported provider
        assertThatThrownBy(() -> manager.authenticate(new OAuth2AuthenticationToken(ghPrincipal, List.of(), "okta")).block())
                .isInstanceOf(InvalidOAuthEmailException.class);
    }
}
