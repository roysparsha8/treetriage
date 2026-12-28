package org.microservicemanagement.treetriage.component;

import org.junit.jupiter.api.Test;
import org.microservicemanagement.treetriage.exception.runtimeexception.BatchJobStartException;
import org.microservicemanagement.treetriage.exception.runtimeexception.BatchJobStopException;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TelemetryBatchSchedulerTest {

    @Test
    void startBatchJobStartsWhenNoInstanceOrCompleted() throws Exception {
        JobOperator jobOperator = mock(JobOperator.class);
        Job job = mock(Job.class);
        JobRepository jobRepository = mock(JobRepository.class);
        TelemetryBatchScheduler scheduler = new TelemetryBatchScheduler(jobOperator, job, jobRepository);

        when(jobRepository.getLastJobInstance("telemetryJob")).thenReturn(null);
        scheduler.startBatchJob();
        verify(jobOperator).start(eq(job), any(JobParameters.class));

        JobInstance completedInstance = mock(JobInstance.class);
        JobExecution completedExec = mock(JobExecution.class);
        when(completedExec.getStatus()).thenReturn(BatchStatus.COMPLETED);
        when(completedInstance.getJobExecutions()).thenReturn(List.of(completedExec));
        when(jobRepository.getLastJobInstance("telemetryJob")).thenReturn(completedInstance);

        scheduler.startBatchJob();
        verify(jobOperator, times(2)).start(eq(job), any(JobParameters.class));
    }

    @Test
    void startBatchJobRestartsWhenStoppedOrFailedAndWrapsException() throws Exception {
        JobOperator jobOperator = mock(JobOperator.class);
        Job job = mock(Job.class);
        JobRepository jobRepository = mock(JobRepository.class);
        TelemetryBatchScheduler scheduler = new TelemetryBatchScheduler(jobOperator, job, jobRepository);

        JobInstance instance = mock(JobInstance.class);
        JobExecution exec = mock(JobExecution.class);
        when(exec.getStatus()).thenReturn(BatchStatus.STOPPED);
        when(instance.getJobExecutions()).thenReturn(List.of(exec));
        when(jobRepository.getLastJobInstance("telemetryJob")).thenReturn(instance);

        scheduler.startBatchJob();
        verify(jobOperator).restart(exec);

        when(exec.getStatus()).thenReturn(BatchStatus.FAILED);
        scheduler.startBatchJob();
        verify(jobOperator, times(2)).restart(exec);

        when(exec.getStatus()).thenReturn(BatchStatus.STARTED);
        scheduler.startBatchJob();
        verifyNoMoreInteractions(jobOperator);

        when(jobRepository.getLastJobInstance("telemetryJob")).thenReturn(null);
        when(jobOperator.start(eq(job), any(JobParameters.class)))
                .thenThrow(new JobExecutionAlreadyRunningException("running"));
        assertThatThrownBy(scheduler::startBatchJob)
                .isInstanceOf(BatchJobStartException.class)
                .hasMessage("Error in starting batch job");
    }

    @Test
    void stopBatchJobStopsOrThrowsExpectedExceptions() throws Exception {
        JobOperator jobOperator = mock(JobOperator.class);
        Job job = mock(Job.class);
        JobRepository jobRepository = mock(JobRepository.class);
        TelemetryBatchScheduler scheduler = new TelemetryBatchScheduler(jobOperator, job, jobRepository);

        when(jobRepository.getLastJobInstance("telemetryJob")).thenReturn(null);
        assertThatThrownBy(scheduler::stopBatchJob)
                .isInstanceOf(BatchJobStopException.class)
                .hasMessage("No batch job execution found to be stopped");

        JobInstance instance = mock(JobInstance.class);
        JobExecution exec = mock(JobExecution.class);
        when(instance.getJobExecutions()).thenReturn(List.of(exec));
        when(jobRepository.getLastJobInstance("telemetryJob")).thenReturn(instance);

        scheduler.stopBatchJob();
        verify(jobOperator).stop(exec);

        doThrow(new JobExecutionNotRunningException("not running")).when(jobOperator).stop(exec);
        assertThatThrownBy(scheduler::stopBatchJob)
                .isInstanceOf(BatchJobStopException.class)
                .hasMessage("The job execution is not running");
    }
}
