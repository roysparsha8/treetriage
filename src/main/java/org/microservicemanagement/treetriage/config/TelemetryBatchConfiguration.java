package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.component.SynchronousTelemetryStateStore;
import org.microservicemanagement.treetriage.component.predictor.implementation.SystemTelemetryToIncidentResultPredictor;
import org.microservicemanagement.treetriage.data.batch.IncidentResult;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.utils.RedisKeyCreator;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

@Configuration
@EnableBatchProcessing(taskExecutorRef = "batchTaskExecutor")
public class TelemetryBatchConfiguration {
    private final SystemTelemetryToIncidentResultPredictor predictor;
    private final SynchronousTelemetryStateStore stateStore;
    private final String readSqlString;
    private final String writeSqlString;

    public TelemetryBatchConfiguration(@Qualifier(value = "onnxPredictor") SystemTelemetryToIncidentResultPredictor predictor, SynchronousTelemetryStateStore stateStore) {
        this.predictor = predictor;
        this.stateStore = stateStore;
        readSqlString = "select * from system_telemetry order by timestamp, created_at, id";
        writeSqlString = "insert into incident_result(timestamp, system_telemetry_id, decision_tree_id, classification_result) values (?, ?, ?, ?)";
    }

    private SystemTelemetry resultSetToSystemTelemetry(ResultSet resultSet) throws SQLException {
        return new SystemTelemetry(
                resultSet.getLong("id"),
                resultSet.getTimestamp("created_at").toInstant(),
                resultSet.getTimestamp("timestamp").toInstant(),
                resultSet.getString("service_id"),
                Environment.fromValue(resultSet.getString("environment")),
                resultSet.getDouble("cpu_utilization"),
                resultSet.getLong("memory_usage_bytes"),
                resultSet.getDouble("http_server_error_rate"),
                resultSet.getDouble("average_response_time_ms"),
                resultSet.getLong("db_active_connections"),
                resultSet.getLong("db_connection_timeouts"),
                resultSet.getLong("thread_count")
        );
    }

    @Bean(value = "telemetryJob")
    public Job telemetryJob(JobRepository jobRepository, Step telemetryStep) {
        return new JobBuilder("telemetryJob", jobRepository)
                .start(telemetryStep)
                .build();
    }

    @Bean
    public Step telemetryStep(JobRepository jobRepository, ItemReader<SystemTelemetry> reader, ItemProcessor<SystemTelemetry, IncidentResult> processor, ItemWriter<IncidentResult> writer) {
        return new StepBuilder("telemetryStep", jobRepository)
                .<SystemTelemetry, IncidentResult>chunk(10)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public JdbcCursorItemReader<SystemTelemetry> reader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<SystemTelemetry>()
                .name("telemetryReader")
                .dataSource(dataSource)
                .sql(readSqlString)
                .rowMapper((rs, rowNum) -> resultSetToSystemTelemetry(rs))
                .saveState(true)
                .build();
    }

    @Bean
    public ItemProcessor<SystemTelemetry, IncidentResult> processor() {
        return predictor::predict;
    }

    @Bean
    public ItemWriter<IncidentResult> writer(JdbcTemplate jdbcTemplate) {
        return itemChunk -> {
            itemChunk.forEach(item -> jdbcTemplate.update(writeSqlString, Timestamp.from(item.timestamp()), item.systemTelemetryId(), item.decisionTreeId(), item.classificationResult().getValue()));
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            itemChunk.forEach(item -> {
                                SystemTelemetry systemTelemetry = jdbcTemplate.queryForObject("select * from system_telemetry where id = ?", (rs, rowNum) -> resultSetToSystemTelemetry(rs), item.systemTelemetryId());
                                String key = RedisKeyCreator.getRedisKey(systemTelemetry);
                                stateStore.addQueue(key, systemTelemetry);
                                stateStore.maintainQueueSize(key, 10L);
                            });
                        }
                    }
            );
        };
    }
}
