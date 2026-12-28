package org.microservicemanagement.treetriage.component.authentication;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class KeyRouterReactiveJwtDecoderTest {

    private String createSignedToken(KeyPair kp, String kid, String issuer, List<String> audience) throws Exception {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("42")
                .issuer(issuer)
                .audience(audience)
                .issueTime(Date.from(now))
                .notBeforeTime(Date.from(now.minusSeconds(5)))
                .expirationTime(Date.from(now.plusSeconds(3600)))
                .claim("roles", List.of("DEVELOPER"))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(kid).build(), claims);
        jwt.sign(new RSASSASigner(kp.getPrivate()));
        return jwt.serialize();
    }

    @Test
    void decodeCachesDecoderAndValidatesClaims() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();

        JwtKmsKeyManager keyManager = mock(JwtKmsKeyManager.class);
        when(keyManager.getPublicKey("kid-1")).thenReturn(Mono.just((RSAPublicKey) kp.getPublic()));

        KeyRouterReactiveJwtDecoder decoder = new KeyRouterReactiveJwtDecoder(keyManager, new ObjectMapper());
        ReflectionTestUtils.setField(decoder, "issuer", "treetriage");
        ReflectionTestUtils.setField(decoder, "audience", List.of("treetriage-api"));

        String validToken = createSignedToken(kp, "kid-1", "treetriage", List.of("treetriage-api"));

        Jwt decoded1 = decoder.decode(validToken).block();
        Jwt decoded2 = decoder.decode(validToken).block();

        assertThat(decoded1).isNotNull();
        assertThat(decoded1.getSubject()).isEqualTo("42");
        assertThat(decoded2).isNotNull();
        verify(keyManager, times(1)).getPublicKey("kid-1");

        // Invalid issuer
        String badIssuer = createSignedToken(kp, "kid-1", "other", List.of("treetriage-api"));
        assertThatThrownBy(() -> decoder.decode(badIssuer).block())
                .isInstanceOf(InvalidJwtTokenException.class);

        // Invalid audience
        String badAudience = createSignedToken(kp, "kid-1", "treetriage", List.of("other-api"));
        assertThatThrownBy(() -> decoder.decode(badAudience).block())
                .isInstanceOf(InvalidJwtTokenException.class);

        // Malformed token
        assertThatThrownBy(() -> decoder.decode("not-a-jwt").block())
                .isInstanceOf(InvalidJwtTokenException.class);
    }
}
