package org.microservicemanagement.treetriage.config;

import org.microservicemanagement.treetriage.enums.Environment;
import org.microservicemanagement.treetriage.model.IncidentResult;
import org.microservicemanagement.treetriage.model.SystemTelemetry;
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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class TelemetryBatchConfiguration {
    @Bean
    public Job telemetryJob(JobRepository jobRepository, Step telemetryStep) {
        return new JobBuilder("telemetryJob", jobRepository)
                .start(telemetryStep)
                .build();
    }

    @Bean
    public Step telemetryStep(JobRepository jobRepository, ItemReader<SystemTelemetry> reader, ItemProcessor<SystemTelemetry, IncidentResult> processor, ItemWriter<IncidentResult> writer) {
        return new StepBuilder("telemetryStep", jobRepository)
                .<SystemTelemetry, IncidentResult>chunk(2)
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
                .sql("select * from system_telemetry order by timestamp, created_at, id")
                .rowMapper((rs, rowNum) -> new SystemTelemetry(
                        rs.getTimestamp("timestamp").toInstant(),
                        rs.getString("service_id"),
                        Environment.valueOf(rs.getString("environment")),
                        rs.getDouble("cpu_utilization"),
                        rs.getLong("memory_usage_bytes"),
                        rs.getDouble("http_server_error_rate"),
                        rs.getDouble("average_response_time_ms"),
                        rs.getLong("db_active_connections"),
                        rs.getLong("db_connection_timeouts"),
                        rs.getLong("thread_count")
                ))
                .build();
    }

    @Bean
    public ItemProcessor<SystemTelemetry, IncidentResult> processor() {
        return item -> new IncidentResult();
    }

    @Bean
    public ItemWriter<IncidentResult> writer() {
        return items -> {
            for(IncidentResult item : items) {
                System.out.println(item);
            }
        };
    }

}
