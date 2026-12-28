package org.microservicemanagement.treetriage.component.authentication;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.serviceexception.InvalidJwtTokenException;
import org.microservicemanagement.treetriage.exception.serviceexception.PublicKeyRetrievalException;
import org.microservicemanagement.treetriage.model.SecurityKey;
import org.microservicemanagement.treetriage.repository.SecurityKeyRepository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.kms.KmsAsyncClient;
import software.amazon.awssdk.services.kms.model.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPublicKey;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwtKmsKeyManagerTest {

    @Test
    void generateKeyAndGetLatestKeyId() {
        KmsAsyncClient kms = mock(KmsAsyncClient.class);
        SecurityKeyRepository repo = mock(SecurityKeyRepository.class);
        JwtKmsKeyManager manager = new JwtKmsKeyManager(kms, repo);

        CreateKeyResponse createResp = CreateKeyResponse.builder()
                .keyMetadata(KeyMetadata.builder().keyId("kid-123").build())
                .build();
        ScheduleKeyDeletionResponse delResp = ScheduleKeyDeletionResponse.builder()
                .keyId("kid-123")
                .build();

        when(kms.createKey(any(CreateKeyRequest.class))).thenReturn(CompletableFuture.completedFuture(createResp));
        when(repo.deleteAll()).thenReturn(Mono.empty());
        when(repo.save(any(SecurityKey.class))).thenReturn(Mono.just(new SecurityKey("kid-123", "BOTH")));
        when(kms.scheduleKeyDeletion(any(ScheduleKeyDeletionRequest.class)))
                .thenReturn(CompletableFuture.completedFuture(delResp));
        when(repo.getActiveKey()).thenReturn(Mono.just("kid-123"));

        assertThat(manager.generateKey().block()).isEqualTo("kid-123");
        assertThat(manager.getLatestKeyId().block()).isEqualTo("kid-123");
    }

    @Test
    void getPublicKeyDecodesRsaAndMapsErrors() throws Exception {
        KmsAsyncClient kms = mock(KmsAsyncClient.class);
        SecurityKeyRepository repo = mock(SecurityKeyRepository.class);
        JwtKmsKeyManager manager = new JwtKmsKeyManager(kms, repo);

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();

        GetPublicKeyResponse pkResp = GetPublicKeyResponse.builder()
                .publicKey(SdkBytes.fromByteArray(kp.getPublic().getEncoded()))
                .build();
        when(kms.getPublicKey(any(GetPublicKeyRequest.class))).thenReturn(CompletableFuture.completedFuture(pkResp));

        RSAPublicKey loaded = manager.getPublicKey("kid-123").block();
        assertThat(loaded).isEqualTo(kp.getPublic());

        // Invalid bytes -> PublicKeyRetrievalException
        GetPublicKeyResponse badBytesResp = GetPublicKeyResponse.builder()
                .publicKey(SdkBytes.fromByteArray(new byte[]{1, 2, 3}))
                .build();
        when(kms.getPublicKey(any(GetPublicKeyRequest.class))).thenReturn(CompletableFuture.completedFuture(badBytesResp));
        assertThatThrownBy(() -> manager.getPublicKey("kid-bad").block())
                .isInstanceOf(PublicKeyRetrievalException.class);

        // KMS exceptions mapped appropriately
        when(kms.getPublicKey(any(GetPublicKeyRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(DependencyTimeoutException.builder().message("timeout").build()));
        assertThatThrownBy(() -> manager.getPublicKey("kid-1").block())
                .isInstanceOf(PublicKeyRetrievalException.class);

        when(kms.getPublicKey(any(GetPublicKeyRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(KmsInternalException.builder().message("internal").build()));
        assertThatThrownBy(() -> manager.getPublicKey("kid-2").block())
                .isInstanceOf(PublicKeyRetrievalException.class);

        when(kms.getPublicKey(any(GetPublicKeyRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(KmsInvalidStateException.builder().message("state").build()));
        assertThatThrownBy(() -> manager.getPublicKey("kid-3").block())
                .isInstanceOf(PublicKeyRetrievalException.class);

        when(kms.getPublicKey(any(GetPublicKeyRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(InvalidGrantTokenException.builder().message("grant").build()));
        assertThatThrownBy(() -> manager.getPublicKey("kid-4").block())
                .isInstanceOf(PublicKeyRetrievalException.class);

        when(kms.getPublicKey(any(GetPublicKeyRequest.class)))
                .thenReturn(CompletableFuture.failedFuture(NotFoundException.builder().message("not found").build()));
        assertThatThrownBy(() -> manager.getPublicKey("kid-5").block())
                .isInstanceOf(InvalidJwtTokenException.class);
    }
}
