package org.microservicemanagement.treetriage.component.authentication;

import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.microservicemanagement.treetriage.exception.serviceexception.PublicKeyRetrievalException;
import org.microservicemanagement.treetriage.model.SecurityKey;
import org.microservicemanagement.treetriage.repository.SecurityKeyRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.services.kms.KmsAsyncClient;
import software.amazon.awssdk.services.kms.model.*;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;

@Component
public class JwtKmsKeyManager {
    private final KmsAsyncClient kmsAsyncClient;
    private final SecurityKeyRepository repository;

    public JwtKmsKeyManager(KmsAsyncClient kmsAsyncClient, SecurityKeyRepository repository) {
        this.kmsAsyncClient = kmsAsyncClient;
        this.repository = repository;
    }

    // This method performs key rotation
    @Scheduled(cron = "0 0 0 1 1,7 *", zone = "Asia/Kolkata")
    public Mono<String> generateKey() {
        CreateKeyRequest request = CreateKeyRequest.builder()
                .keySpec(KeySpec.RSA_2048)
                .keyUsage(KeyUsageType.SIGN_VERIFY)
                .build();
        return Mono.fromFuture(kmsAsyncClient.createKey(request))
                .flatMap(response -> repository.deleteAll()
                        .then(repository.save(new SecurityKey(response.keyMetadata().keyId(), "BOTH")).map(SecurityKey::getKid))
                )
                .flatMap(kid -> {
                    ScheduleKeyDeletionRequest deletionRequest = ScheduleKeyDeletionRequest.builder()
                            .keyId(kid)
                            .pendingWindowInDays(366)
                            .build();
                    return Mono.fromFuture(kmsAsyncClient.scheduleKeyDeletion(deletionRequest)).map(ScheduleKeyDeletionResponse::keyId);
                });
    }

    public Mono<String> getLatestKeyId() {
        return repository.getActiveKey();
    }

    public Mono<RSAPublicKey> getPublicKey(String kid) throws PublicKeyRetrievalException {
        GetPublicKeyRequest request = GetPublicKeyRequest.builder().keyId(kid).build();
        return Mono.fromFuture(kmsAsyncClient.getPublicKey(request))
                .onErrorMap(e -> switch(e) {
                    case DependencyTimeoutException dte -> new PublicKeyRetrievalException("Error in getting public key", dte);
                    case KmsInternalException kie -> new PublicKeyRetrievalException("Error in getting public key", kie);
                    case KmsInvalidStateException kise -> new PublicKeyRetrievalException("Error in getting public key", kise);
                    case InvalidGrantTokenException gte -> new PublicKeyRetrievalException("Error in getting public key", gte);
                    default -> new InvalidJwtTokenException("JWT token is invalid");
                })
                .map(response -> {
            try {
                KeyFactory factory = KeyFactory.getInstance("RSA");
                X509EncodedKeySpec spec = new X509EncodedKeySpec(response.publicKey().asByteArray());
                return (RSAPublicKey) factory.generatePublic(spec);
            } catch(NoSuchAlgorithmException | NullPointerException | InvalidKeySpecException e) {
                throw new PublicKeyRetrievalException("Error in getting public key", e);
            }
        });
    }
}
