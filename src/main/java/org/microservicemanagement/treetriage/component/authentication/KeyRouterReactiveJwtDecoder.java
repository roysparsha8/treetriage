package org.microservicemanagement.treetriage.component.authentication;

import com.nimbusds.jwt.SignedJWT;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.NonNull;
import org.microservicemanagement.treetriage.data.authentication.UserJwtHeader;
import org.microservicemanagement.treetriage.data.authentication.UserJwtPayload;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.text.ParseException;
import java.util.*;

@Component
public class KeyRouterReactiveJwtDecoder implements ReactiveJwtDecoder {
    private Map<String, ReactiveJwtDecoder> keyMap;
    private final JwtKmsKeyManager keyManager;
    private final ObjectMapper objectMapper;
    private final OAuth2TokenValidator<Jwt> validator;

    @Value(value = "${authentication.jwt.payload.issuer:treetriage}")
    private String issuer;

    @Value(value = "${authentication.jwt.payload.audience:treetriage-api}")
    private List<String> audience;

    public KeyRouterReactiveJwtDecoder(JwtKmsKeyManager keyManager, ObjectMapper objectmapper) {
        keyMap = new HashMap<>();
        this.keyManager = keyManager;
        this.objectMapper = objectmapper;
        OAuth2TokenValidator<Jwt> defaultValidator = JwtValidators.createDefault();
        OAuth2TokenValidator<Jwt> customValidator = jwt -> {
            String jwtIssuer = jwt.getClaimAsString("iss");
            if(!issuer.equals(jwtIssuer)) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_issuer"));
            }
            List<String> jwtAudList = jwt.getAudience();
            Set<String> jwtAudience = jwtAudList != null ? new HashSet<>(jwtAudList) : Set.of();
            Set<String> addedAudience = new HashSet<>(audience);
            if(!jwtAudience.equals(addedAudience)) {
                return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_audience"));
            }
            return OAuth2TokenValidatorResult.success();
        };
        validator = new DelegatingOAuth2TokenValidator<>(defaultValidator, customValidator);
    }

    @Override
    public Mono<Jwt> decode(@NotNull String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            String kid = objectMapper.readValue(signedJWT.getHeader().toString(), UserJwtHeader.class).kid();
            if (!keyMap.containsKey(kid)) {
                return keyManager.getPublicKey(kid).map(publicKey -> NimbusReactiveJwtDecoder
                                .withPublicKey(publicKey)
                                .signatureAlgorithm(SignatureAlgorithm.RS256)
                                .build()
                        )
                        .flatMap(decoder -> {
                            decoder.setJwtValidator(validator);
                            keyMap.put(kid, decoder);
                            return decoder.decode(token);
                        })
                        .onErrorMap(e -> new InvalidJwtTokenException("The jwt token is invalid", e));
            } else {
                return keyMap.get(kid).decode(token)
                        .onErrorMap(e -> new InvalidJwtTokenException("The jwt token is invalid", e));
            }
        } catch(ParseException | RuntimeException e) {
            return Mono.error(new InvalidJwtTokenException("The jwt token is invalid", e));
        }
    }
}
