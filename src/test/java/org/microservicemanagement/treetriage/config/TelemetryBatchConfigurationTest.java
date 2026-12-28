package org.microservicemanagement.treetriage.config;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.component.SynchronousTelemetryStateStore;
import org.microservicemanagement.treetriage.component.predictor.implementation.SystemTelemetryToIncidentResultPredictor;
import org.microservicemanagement.treetriage.data.batch.IncidentResult;
import org.microservicemanagement.treetriage.data.batch.SystemTelemetry;
import org.microservicemanagement.treetriage.enums.Environment;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TelemetryBatchConfigurationTest {

    @SuppressWarnings("unchecked")
    @Test
    void batchBeansAndWriterAfterCommitWork() throws Exception {
        SystemTelemetryToIncidentResultPredictor predictor = mock(SystemTelemetryToIncidentResultPredictor.class);
        SynchronousTelemetryStateStore stateStore = mock(SynchronousTelemetryStateStore.class);
        TelemetryBatchConfiguration config = new TelemetryBatchConfiguration(predictor, stateStore);

        DataSource ds = mock(DataSource.class);
        var reader = config.reader(ds);
        assertThat(reader).isNotNull();

        Instant now = Instant.now();
        ResultSet rs = mock(ResultSet.class);
        when(rs.getLong("id")).thenReturn(5L);
        when(rs.getTimestamp("created_at")).thenReturn(Timestamp.from(now));
        when(rs.getTimestamp("timestamp")).thenReturn(Timestamp.from(now));
        when(rs.getString("service_id")).thenReturn("svc");
        when(rs.getString("environment")).thenReturn("production");
        when(rs.getDouble("cpu_utilization")).thenReturn(10.0);
        when(rs.getLong("memory_usage_bytes")).thenReturn(100L);
        when(rs.getDouble("http_server_error_rate")).thenReturn(0.1);
        when(rs.getDouble("average_response_time_ms")).thenReturn(20.0);
        when(rs.getLong("db_active_connections")).thenReturn(1L);
        when(rs.getLong("db_connection_timeouts")).thenReturn(0L);
        when(rs.getLong("thread_count")).thenReturn(5L);
        SystemTelemetry mapped = org.springframework.test.util.ReflectionTestUtils.invokeMethod(config, "resultSetToSystemTelemetry", rs);
        assertThat(mapped).isNotNull();
        assertThat(mapped.id()).isEqualTo(5L);
        assertThat(mapped.environment()).isEqualTo(Environment.PRODUCTION);
        SystemTelemetry st = new SystemTelemetry(
                5L, now, now, "svc", Environment.PRODUCTION,
                10.0, 100L, 0.1, 20.0, 1L, 0L, 5L
        );
        IncidentResult ir = new IncidentResult(null, null, now, 5L, 1L, "healthy");
        when(predictor.predict(st)).thenReturn(ir);

        ItemProcessor<SystemTelemetry, IncidentResult> processor = config.processor();
        assertThat(processor.process(st)).isEqualTo(ir);

        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject(anyString(), any(RowMapper.class), eq(5L))).thenReturn(st);

        ItemWriter<IncidentResult> writer = config.writer(jdbcTemplate);
        TransactionSynchronizationManager.initSynchronization();
        try {
            writer.write(new Chunk<>(List.of(ir)));
            verify(jdbcTemplate).update(anyString(), any(Timestamp.class), eq(5L), eq(1L), eq("healthy"));

            for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
                sync.afterCommit();
            }
            verify(stateStore).addQueue("svc:production", st);
            verify(stateStore).maintainQueueSize("svc:production", 10L);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }

        JobRepository jobRepository = mock(JobRepository.class);
        Step step = config.telemetryStep(jobRepository, mock(ItemReader.class), processor, writer);
        Job job = config.telemetryJob(jobRepository, step);
        assertThat(step).isNotNull();
        assertThat(job).isNotNull();
    }
}
