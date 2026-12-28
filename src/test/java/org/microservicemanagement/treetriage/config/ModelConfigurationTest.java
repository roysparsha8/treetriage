package org.microservicemanagement.treetriage.config;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.data.configuration.ModelPathName;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ModelConfigurationTest {

    @SuppressWarnings("unchecked")
    @Test
    void downloadsModelAndClarificationFromS3WhenMissingAndReusesWhenCached() throws Exception {
        long testModelId = 987654L;
        Path onnxPath = Path.of("/tmp/MODEL_" + testModelId + ".onnx");
        Path jsonPath = Path.of("/tmp/MODEL_" + testModelId + ".json");
        Files.deleteIfExists(onnxPath);
        Files.deleteIfExists(jsonPath);

        try {
            JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
            S3Client s3Client = mock(S3Client.class);
            ModelConfiguration config = new ModelConfiguration();

            when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(testModelId)))
                    .thenReturn(new ModelPathName("s3://test-bucket/models/", "MODEL_" + testModelId + ".onnx"));
            when(s3Client.getObject(any(GetObjectRequest.class), any(ResponseTransformer.class)))
                    .thenAnswer(inv -> {
                        // Create the file so resource exists on second call
                        GetObjectRequest req = inv.getArgument(0);
                        if (req.key().endsWith(".json")) {
                            Files.writeString(jsonPath, "{}");
                        } else {
                            Files.writeString(onnxPath, "onnx");
                        }
                        return GetObjectResponse.builder().build();
                    });

            Resource modelRes = config.getOnnxSystemTelemetryToIncidentResultModel(testModelId, jdbcTemplate, s3Client);
            Resource jsonRes = config.getModelClarification(testModelId, jdbcTemplate, s3Client);
            assertThat(modelRes.exists()).isTrue();
            assertThat(jsonRes.exists()).isTrue();

            // Second call should hit local file cache without calling S3 again
            config.getOnnxSystemTelemetryToIncidentResultModel(testModelId, jdbcTemplate, s3Client);
            config.getModelClarification(testModelId, jdbcTemplate, s3Client);
            verify(s3Client, times(2)).getObject(any(GetObjectRequest.class), any(ResponseTransformer.class));
        } finally {
            Files.deleteIfExists(onnxPath);
            Files.deleteIfExists(jsonPath);
        }
    }
}
