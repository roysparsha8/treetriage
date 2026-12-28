package org.microservicemanagement.treetriage.config;

import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import io.r2dbc.spi.ConnectionFactory;
import io.r2dbc.spi.ConnectionFactoryMetadata;
import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.component.converters.ObfuscateIdUrlConverter;
import org.microservicemanagement.treetriage.component.obfuscator.IdObfuscator;
import org.microservicemanagement.treetriage.exception.runtimeexception.OnnxRuntimeConfigurationException;
import org.microservicemanagement.treetriage.exception.runtimeexception.ResourceReadException;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.format.FormatterRegistry;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.services.kms.KmsAsyncClient;
import software.amazon.awssdk.services.s3.S3Client;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SimpleConfigsTest {

    @Test
    void awsKmsAndS3ClientConfigsCreateClients() {
        AwsCredentialsProviderConfiguration awsConfig = new AwsCredentialsProviderConfiguration();
        AwsCredentialsProvider creds = awsConfig.createAwsCredentialsProvider("ak", "sk");
        assertThat(creds.resolveCredentials().accessKeyId()).isEqualTo("ak");

        KmsAsyncClientConfiguration kmsConfig = new KmsAsyncClientConfiguration();
        try (KmsAsyncClient c1 = kmsConfig.kmsAsyncClient("http://localhost:9000", "ap-south-1", creds);
             KmsAsyncClient c2 = kmsConfig.kmsAsyncClient("", "ap-south-1", creds);
             KmsAsyncClient c3 = kmsConfig.kmsAsyncClient("http://[::1", "ap-south-1", creds)) {
            assertThat(c1).isNotNull();
            assertThat(c2).isNotNull();
            assertThat(c3).isNotNull();
        }

        S3ClientConfiguration s3Config = new S3ClientConfiguration();
        try (S3Client s1 = s3Config.s3Client("http://localhost:9000", "ap-south-1", creds, true);
             S3Client s2 = s3Config.s3Client("", "ap-south-1", creds, false);
             S3Client s3 = s3Config.s3Client("http://[::1", "ap-south-1", creds, true)) {
            assertThat(s1).isNotNull();
            assertThat(s2).isNotNull();
            assertThat(s3).isNotNull();
        }
    }

    @Test
    void batchExecutorJacksonObjectMapperWebClientAndFormattersWork() {
        BatchExecutorThreadConfiguration batchConfig = new BatchExecutorThreadConfiguration();
        assertThat(batchConfig.getBatchTaskExecutor().getThreadNamePrefix()).isEqualTo("treetriage-batch-");

        DataSourceConfiguration dsConfig = new DataSourceConfiguration();
        assertThat(dsConfig.dataSource()).isNotNull();

        ObjectMapperCreator mapperCreator = new ObjectMapperCreator();
        assertThat(mapperCreator.getObjectMapper()).isNotNull();

        JacksonConfiguration jacksonConfig = new JacksonConfiguration();
        AutowireCapableBeanFactory beanFactory = mock(AutowireCapableBeanFactory.class);
        JsonMapper.Builder builder = JsonMapper.builder();
        jacksonConfig.jacksonCustomizer(beanFactory).customize(builder);
        assertThat(builder.build()).isNotNull();

        ObfuscateIdUrlConverter urlConverter = new ObfuscateIdUrlConverter(new IdObfuscator("salt", 12));
        ObfuscateIdWebFluxConfigurer webFluxConfigurer = new ObfuscateIdWebFluxConfigurer(urlConverter);
        FormatterRegistry registry = mock(FormatterRegistry.class);
        webFluxConfigurer.addFormatters(registry);
        verify(registry).addConverter(urlConverter);

        WebClientConfiguration webClientConfig = new WebClientConfiguration();
        assertThat(webClientConfig.webClient()).isNotNull();
    }

    @Test
    void onnxR2dbcRedisAndJwtConverterConfigsWork() throws Exception {
        OnnxConfiguration onnxConfig = new OnnxConfiguration();
        OrtEnvironment env = onnxConfig.getOrtEnvironment();
        try (OrtSession session = onnxConfig.getOrtSession(new ClassPathResource("models/MODEL_1.onnx"), env)) {
            assertThat(session.getInputNames()).isNotEmpty();
        }

        Resource brokenResource = mock(Resource.class);
        when(brokenResource.getContentAsByteArray()).thenThrow(new IOException("io"));
        assertThatThrownBy(() -> onnxConfig.getOrtSession(brokenResource, env))
                .isInstanceOf(ResourceReadException.class);

        Resource invalidOnnx = mock(Resource.class);
        when(invalidOnnx.getContentAsByteArray()).thenReturn(new byte[]{1, 2, 3, 4});
        assertThatThrownBy(() -> onnxConfig.getOrtSession(invalidOnnx, env))
                .isInstanceOf(OnnxRuntimeConfigurationException.class);

        ConnectionFactory cf = mock(ConnectionFactory.class);
        ConnectionFactoryMetadata meta = mock(ConnectionFactoryMetadata.class);
        when(meta.getName()).thenReturn("PostgreSQL");
        when(cf.getMetadata()).thenReturn(meta);
        R2dbcConfiguration r2dbcConfig = new R2dbcConfiguration(new ObjectMapper());
        assertThat(r2dbcConfig.getR2dbcCustomConversions(cf)).isNotNull();

        RedisConfiguration redisConfig = new RedisConfiguration();
        assertThat(redisConfig.getReactiveRedisTemplate(mock(ReactiveRedisConnectionFactory.class))).isNotNull();

        ReactiveJwtAuthenticationConverterAdapterConfiguration jwtAdapterConfig =
                new ReactiveJwtAuthenticationConverterAdapterConfiguration();
        Converter<Jwt, Mono<AbstractAuthenticationToken>> converter = jwtAdapterConfig.jwtAuthenticationConverter();
        Jwt jwt = Jwt.withTokenValue("tok")
                .header("alg", "RS256")
                .subject("1")
                .claim("roles", List.of("DEVELOPER", "SRE"))
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .build();
        AbstractAuthenticationToken token = converter.convert(jwt).block();
        assertThat(token).isNotNull();
        assertThat(token.getAuthorities()).extracting("authority")
                .contains("ROLE_DEVELOPER", "ROLE_SRE");
    }
}
