package org.microservicemanagement.treetriage.component;

import org.microservicemanagement.treetriage.exception.runtimeexception.BatchJobStartException;
import org.microservicemanagement.treetriage.exception.runtimeexception.BatchJobStopException;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.JobInstance;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.*;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TelemetryBatchScheduler {
    private final JobOperator jobOperator;
    private final Job telemetryJob;
    private final JobRepository jobRepository;

    public TelemetryBatchScheduler(JobOperator jobOperator, @Qualifier(value = "telemetryJob") Job telemetryJob, JobRepository jobRepository) {
        this.jobOperator = jobOperator;
        this.telemetryJob = telemetryJob;
        this.jobRepository = jobRepository;
    }

    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Kolkata")
    public void startBatchJob() throws BatchJobStartException {
        JobInstance jobInstance = jobRepository.getLastJobInstance("telemetryJob");
        JobExecution jobExecution = jobInstance != null ? jobInstance.getJobExecutions().getLast() : null;
        try {
            if (jobExecution == null || jobExecution.getStatus() == BatchStatus.COMPLETED) {
                JobParameters jobParameters = new JobParametersBuilder().toJobParameters();
                jobOperator.start(telemetryJob, jobParameters);
            } else if(jobExecution.getStatus() == BatchStatus.STOPPED || jobExecution.getStatus() == BatchStatus.FAILED) {
                jobOperator.restart(jobExecution);
            }
        } catch(JobExecutionAlreadyRunningException | JobRestartException | JobInstanceAlreadyCompleteException | InvalidJobParametersException e) {
            throw new BatchJobStartException("Error in starting batch job", e);
        }
    }

    @Scheduled(cron = "0 0 5 * * *", zone = "Asia/Kolkata")
    public void stopBatchJob() throws BatchJobStopException {
        JobInstance jobInstance = jobRepository.getLastJobInstance("telemetryJob");
        JobExecution jobExecution = jobInstance != null ? jobInstance.getJobExecutions().getLast() : null;
        if(jobExecution == null) {
            throw new BatchJobStopException("No batch job execution found to be stopped");
        } else {
            try {
                jobOperator.stop(jobExecution);
            } catch(JobExecutionNotRunningException e) {
                throw new BatchJobStopException("The job execution is not running", e);
            }
        }
    }
}
