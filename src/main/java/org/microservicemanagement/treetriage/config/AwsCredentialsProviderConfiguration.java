package org.microservicemanagement.treetriage.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;

@Configuration
public class AwsCredentialsProviderConfiguration {
    @Bean
    public AwsCredentialsProvider createAwsCredentialsProvider(
            @Value(value = "${storage.s3.access-key:}") String accessKey,
            @Value(value = "${storage.s3.secret-key:}") String secretKey
    ) {
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        return StaticCredentialsProvider.create(credentials);
    }
}
