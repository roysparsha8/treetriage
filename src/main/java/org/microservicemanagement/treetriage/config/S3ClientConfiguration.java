package org.microservicemanagement.treetriage.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

@Configuration
public class S3ClientConfiguration {
    @Lazy
    @Bean(value = "s3ClientBean", destroyMethod = "close")
    public S3Client s3Client(
            @Value(value = "${storage.s3.endpoint:}") String endpoint,
            @Value(value = "${storage.s3.region}") String region,
            @Value(value = "${storage.s3.access-key}") String accessKey,
            @Value(value = "${storage.s3.secret-key}") String secretKey,
            @Value(value = "${storage.s3.path-style-access}") boolean pathStyleAccess
    ) {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(pathStyleAccess).build());
        if(endpoint != null && !endpoint.isEmpty()) {
            return builder.endpointOverride(URI.create(endpoint)).build();
        } else {
            return builder.build();
        }
    }
}
