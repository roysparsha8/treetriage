package org.microservicemanagement.treetriage.component.authentication;

import org.microservicemanagement.treetriage.data.authentication.UserJwtHeader;
import org.microservicemanagement.treetriage.data.authentication.UserJwtPayload;
import org.microservicemanagement.treetriage.exception.serviceexception.JwtSignException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.*;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsAsyncClient;
import software.amazon.awssdk.services.kms.model.MessageType;
import software.amazon.awssdk.services.kms.model.SignRequest;
import software.amazon.awssdk.services.kms.model.SigningAlgorithmSpec;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.*;

@Component
public class KmsJwtEncoder {
    private final KmsAsyncClient kmsAsyncClient;
    private final ObjectMapper objectMapper;
    private final JwtKmsKeyManager keyManager;
    private final Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

    @Value(value = "${authentication.jwt.payload.issuer:treetriage}")
    private String issuer;

    @Value(value = "${authentication.jwt.payload.audience:treetriage-api}")
    private List<String> audience;

    public KmsJwtEncoder(KmsAsyncClient kmsAsyncClient, ObjectMapper objectMapper, JwtKmsKeyManager keyManager) {
        this.kmsAsyncClient = kmsAsyncClient;
        this.objectMapper = objectMapper;
        this.keyManager = keyManager;
    }

    public Mono<String> encode(Long userId, List<String> roles) {
        Long now = Instant.now().getEpochSecond();
        UserJwtPayload payload = new UserJwtPayload(userId.toString(), issuer, audience, now, now + 3600L, now + 3600L, roles);
        return keyManager.getLatestKeyId().switchIfEmpty(Mono.error(new RuntimeException("Key id not found")))
                .flatMap(kid -> {
                    UserJwtHeader header = new UserJwtHeader("RS256", "JWT", kid);
                    String encodedHeader = encoder.encodeToString(objectMapper.writeValueAsBytes(header));
                    String encodedPayload = encoder.encodeToString(objectMapper.writeValueAsBytes(payload));
                    String headerDotPayload = encodedHeader + "." + encodedPayload;
                    SignRequest request = SignRequest.builder()
                            .keyId(kid)
                            .signingAlgorithm(SigningAlgorithmSpec.RSASSA_PKCS1_V1_5_SHA_256)
                            .messageType(MessageType.RAW)
                            .message(SdkBytes.fromUtf8String(headerDotPayload))
                            .build();
                    return Mono.fromFuture(kmsAsyncClient.sign(request))
                            .onErrorMap(e -> new JwtSignException("Error in signing jwt credentials", e))
                            .map(response -> headerDotPayload + "." + encoder.encodeToString(response.signature().asByteArray()));
                });
    }
}
