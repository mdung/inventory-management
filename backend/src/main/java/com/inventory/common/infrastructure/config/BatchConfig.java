package com.inventory.common.infrastructure.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Bean
    public Job inventoryReconciliationJobBean(
            JobRepository jobRepository,
            Step inventoryReconciliationStep) {
        return new JobBuilder("inventoryReconciliationJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(inventoryReconciliationStep)
                .build();
    }

    @Bean
    public Step inventoryReconciliationStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<?> inventoryReader,
            ItemProcessor<?, ?> inventoryProcessor,
            ItemWriter<?> inventoryWriter) {
        return new StepBuilder("inventoryReconciliationStep", jobRepository)
                .chunk(100, transactionManager)
                .reader(inventoryReader)
                .processor((ItemProcessor<Object, Object>) inventoryProcessor)
                .writer((ItemWriter<Object>) inventoryWriter)
                .build();
    }

    // Additional job and step configurations can be added here
}
