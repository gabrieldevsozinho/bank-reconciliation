package com.bank.reconciliation.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    @Bean
    public Job reconciliationPlaceholderJob(JobRepository jobRepository,
                                             PlatformTransactionManager transactionManager) {
        Step placeholderStep = new StepBuilder("placeholderStep", jobRepository)
                .tasklet((contribution, chunkContext) -> RepeatStatus.FINISHED, transactionManager)
                .build();

        return new JobBuilder("reconciliationPlaceholderJob", jobRepository)
                .start(placeholderStep)
                .build();
    }
}
