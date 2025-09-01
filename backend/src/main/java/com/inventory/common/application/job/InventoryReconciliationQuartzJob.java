package com.inventory.common.application.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.configuration.JobLocator;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryReconciliationQuartzJob implements Job {

    private final JobLauncher jobLauncher;
    private final JobLocator jobLocator;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            log.info("Starting inventory reconciliation job from Quartz scheduler");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();

            org.springframework.batch.core.Job batchJob = jobLocator.getJob("inventoryReconciliationJob");
            jobLauncher.run(batchJob, jobParameters);
            log.info("Inventory reconciliation job completed successfully");
        } catch (Exception e) {
            log.error("Failed to execute inventory reconciliation job", e);
            throw new JobExecutionException("Failed to execute inventory reconciliation job", e);
        }
    }
}
