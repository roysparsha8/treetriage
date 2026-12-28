package org.microservicemanagement.treetriage.utils;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.exception.runtimeexception.InvalidS3UrlException;
import reactor.util.function.Tuple2;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UtilsAndEnumsTest {

    @Test
    void redisKeyCreatorBuildsServiceAndEnvironmentKey() {
        SystemTelemetry telemetry = new SystemTelemetry(
                1L, Instant.now(), Instant.now(), "svc-orders", Environment.PRODUCTION,
                10.0, 1024L, 0.1, 50.0, 5L, 0L, 20L
        );

        assertThat(RedisKeyCreator.getRedisKey(telemetry)).isEqualTo("svc-orders:production");
    }

    @Test
    void urlParserParsesAndCreatesS3Urls() throws InvalidS3UrlException {
        Tuple2<String, String> parsed = UrlParser.parseS3Url("s3://my-bucket/models/MODEL_1.onnx");
        assertThat(parsed.getT1()).isEqualTo("my-bucket");
        assertThat(parsed.getT2()).isEqualTo("models/MODEL_1.onnx");
        assertThat(UrlParser.createS3Url("my-bucket", "models/MODEL_1.onnx"))
                .isEqualTo("s3://my-bucket/models/MODEL_1.onnx");
    }

    @Test
    void urlParserThrowsOnInvalidS3Urls() {
        assertThatThrownBy(() -> UrlParser.parseS3Url("http://my-bucket/key"))
                .isInstanceOf(InvalidS3UrlException.class)
                .hasMessage("Invalid S3 url");

        assertThatThrownBy(() -> UrlParser.parseS3Url("s3://bucket-without-key"))
                .isInstanceOf(InvalidS3UrlException.class)
                .hasMessage("No valid key found");
    }

    @Test
    void environmentEnumMapsValuesAndRejectsUnknown() {
        assertThat(Environment.PRODUCTION.getValue()).isEqualTo("production");
        assertThat(Environment.DEVELOPMENT.getValue()).isEqualTo("development");
        assertThat(Environment.STAGING.getValue()).isEqualTo("staging");

        assertThat(Environment.fromValue("production")).isEqualTo(Environment.PRODUCTION);
        assertThat(Environment.fromValue("development")).isEqualTo(Environment.DEVELOPMENT);
        assertThat(Environment.fromValue("staging")).isEqualTo(Environment.STAGING);

        assertThatThrownBy(() -> Environment.fromValue("qa"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("qa not found");
    }
}
