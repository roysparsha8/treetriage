package org.microservicemanagement.treetriage.config;

import lombok.extern.slf4j.Slf4j;
import org.microservicemanagement.treetriage.data.configuration.ModelPathName;
import org.microservicemanagement.treetriage.exception.runtimeexception.InvalidS3UrlException;
import org.microservicemanagement.treetriage.utils.UrlParser;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import reactor.util.function.Tuple2;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;

import java.nio.file.Path;

@Slf4j
@Configuration
public class ModelConfiguration {
    @Lazy
    @Bean(value = "onnxSystemTelemetryToIncidentResultModel")
    public Resource getOnnxSystemTelemetryToIncidentResultModel(
            @Value(value = "${model.onnx-system-telemetry-to-incident-result-id}") Long modelId,
            JdbcTemplate jdbcTemplate,
            @Qualifier(value = "s3ClientBean") S3Client s3Client
    ) throws InvalidS3UrlException {
        String localModelPath = String.format("/tmp/MODEL_%d.onnx", modelId);
        FileSystemResource resource = new FileSystemResource(localModelPath);
        if(resource.exists()) {
            return resource;
        } else {
            ModelPathName modelPathName = jdbcTemplate.queryForObject(
                    "select model_url, model_name from treetriage_models where id = ?",
                    (resultSet, rowNum) -> new ModelPathName(resultSet.getString("model_url"), resultSet.getString("model_name")),
                    modelId
            );
            String fullModelPath = modelPathName.modelPath() + modelPathName.modelName();
            Tuple2<String, String> bucketPath = UrlParser.parseS3Url(fullModelPath);
            String bucket = bucketPath.getT1();
            log.info(bucket);
            String key = bucketPath.getT2();
            log.info(key);
            GetObjectRequest request = GetObjectRequest.builder().bucket(bucket).key(key).build();
            Path modelPath = Path.of(localModelPath);
            s3Client.getObject(request, ResponseTransformer.toFile(modelPath));
            return new FileSystemResource(localModelPath);
        }
    }

    @Bean(value = "onnxSystemTelemetryToIncidentResultClarification")
    public Resource getModelClarification(
            @Value(value = "${model.onnx-system-telemetry-to-incident-result-id}") Long modelId,
            JdbcTemplate jdbcTemplate,
            @Qualifier(value = "s3ClientBean") S3Client s3Client
    ) throws InvalidS3UrlException {
        String localJsonPath = String.format("/tmp/MODEL_%d.json", modelId);
        FileSystemResource resource = new FileSystemResource(localJsonPath);
        if(resource.exists()) {
            return resource;
        } else {
            ModelPathName modelPathName = jdbcTemplate.queryForObject(
                    "select model_url, model_name from treetriage_models where id = ?",
                    (resultSet, rowNum) -> new ModelPathName(resultSet.getString("model_url"), resultSet.getString("model_name")),
                    modelId
            );
            String fullJsonPath = modelPathName.modelPath() + modelPathName.modelName() + ".json";
            Tuple2<String, String> bucketPath = UrlParser.parseS3Url(fullJsonPath);
            String bucket = bucketPath.getT1();
            String key = bucketPath.getT2();
            GetObjectRequest request = GetObjectRequest.builder().bucket(bucket).key(key).build();
            Path jsonPath = Path.of(localJsonPath);
            s3Client.getObject(request, ResponseTransformer.toFile(jsonPath));
            return new FileSystemResource(localJsonPath);
        }
    }
}
