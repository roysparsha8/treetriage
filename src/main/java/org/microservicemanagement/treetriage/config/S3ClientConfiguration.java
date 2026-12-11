package org.microservicemanagement.treetriage.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;
import java.net.URISyntaxException;

@Slf4j
@Configuration
public class S3ClientConfiguration {
    @Lazy
    @Bean(value = "s3ClientBean", destroyMethod = "close")
    public S3Client s3Client(
            @Value(value = "${storage.s3.endpoint:}") String endpoint,
            @Value(value = "${storage.s3.region}") String region,
            AwsCredentialsProvider credentialsProvider,
            @Value(value = "${storage.s3.path-style-access}") boolean pathStyleAccess
    ) {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider)
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(pathStyleAccess).build());
        if(endpoint != null && !endpoint.isEmpty()) {
            try {
                URI endpointURI = new URI(endpoint);
                return builder.endpointOverride(endpointURI).build();
            } catch(NullPointerException | URISyntaxException e) {
                log.warn("AWS S3 URI is invalid, returning s3 client without configuring URI");
                return builder.build();
            }
        } else {
            return builder.build();
        }
    }
}
