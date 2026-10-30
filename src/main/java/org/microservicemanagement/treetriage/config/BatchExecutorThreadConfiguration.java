package org.microservicemanagement.treetriage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class BatchExecutorThreadConfiguration {
    @Bean(value = "batchTaskExecutor")
    public ThreadPoolTaskExecutor getBatchTaskExecutor() {
        ThreadPoolTaskExecutor batchTaskExecutor = new ThreadPoolTaskExecutor();
        batchTaskExecutor.setCorePoolSize(1);
        batchTaskExecutor.setMaxPoolSize(1);
        batchTaskExecutor.setQueueCapacity(1);
        batchTaskExecutor.setThreadNamePrefix("treetriage-batch-");
        return batchTaskExecutor;
    }
}
