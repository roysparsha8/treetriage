package org.microservicemanagement.treetriage.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.kms.KmsAsyncClient;
import software.amazon.awssdk.services.kms.KmsAsyncClientBuilder;
import software.amazon.awssdk.services.kms.KmsClient;
import software.amazon.awssdk.services.kms.KmsClientBuilder;

import java.net.URI;
import java.net.URISyntaxException;

@Slf4j
@Configuration
public class KmsAsyncClientConfiguration {
    @Lazy
    @Bean(value = "kmsClientBean", destroyMethod = "close")
    public KmsAsyncClient kmsAsyncClient(
            @Value(value = "${storage.s3.endpoint:}") String endpoint,
            @Value(value = "${storage.s3.region}") String region,
            AwsCredentialsProvider credentialsProvider
    ) {
        KmsAsyncClientBuilder builder = KmsAsyncClient.builder().region(Region.of(region)).credentialsProvider(credentialsProvider);
        if(endpoint != null && !endpoint.isEmpty()) {
            try {
                URI endpointURI = new URI(endpoint);
                return builder.endpointOverride(endpointURI).build();
            } catch(NullPointerException | URISyntaxException e) {
                log.warn("AWS KMS URI is invalid, returning kms client without configuring URI");
                return builder.build();
            }
        } else {
            return builder.build();
        }
    }
}
