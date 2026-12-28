package org.microservicemanagement.treetriage.component.authentication;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.serviceexception.JwtSignException;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsAsyncClient;
import software.amazon.awssdk.services.kms.model.SignRequest;
import software.amazon.awssdk.services.kms.model.SignResponse;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KmsJwtEncoderTest {

    @Test
    void encodeBuildsAndSignsJwtAndHandlesErrors() {
        KmsAsyncClient kms = mock(KmsAsyncClient.class);
        JwtKmsKeyManager keyManager = mock(JwtKmsKeyManager.class);
        KmsJwtEncoder encoder = new KmsJwtEncoder(kms, new ObjectMapper(), keyManager);
        ReflectionTestUtils.setField(encoder, "issuer", "treetriage");
        ReflectionTestUtils.setField(encoder, "audience", List.of("treetriage-api"));

        when(keyManager.getLatestKeyId()).thenReturn(Mono.just("kid-1"));
        SignResponse signResponse = SignResponse.builder()
                .signature(SdkBytes.fromUtf8String("sig-bytes"))
                .build();
        when(kms.sign(any(SignRequest.class))).thenReturn(CompletableFuture.completedFuture(signResponse));

        String token = encoder.encode(10L, List.of("DEVELOPER")).block();
        assertThat(token).isNotNull();
        String[] parts = token.split("\\.");
        assertThat(parts).hasSize(3);

        String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        assertThat(headerJson).contains("RS256", "JWT", "kid-1");
        assertThat(payloadJson).contains("\"sub\":\"10\"", "treetriage", "treetriage-api", "DEVELOPER");

        // Error when KMS sign fails
        when(kms.sign(any(SignRequest.class))).thenReturn(CompletableFuture.failedFuture(new RuntimeException("kms down")));
        assertThatThrownBy(() -> encoder.encode(10L, List.of("DEVELOPER")).block())
                .isInstanceOf(JwtSignException.class);

        // Error when no key id found
        when(keyManager.getLatestKeyId()).thenReturn(Mono.empty());
        assertThatThrownBy(() -> encoder.encode(10L, List.of("DEVELOPER")).block())
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Key id not found");
    }
}
