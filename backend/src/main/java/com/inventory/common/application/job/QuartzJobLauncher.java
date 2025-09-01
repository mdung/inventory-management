package com.inventory.common.application.job;

import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.configuration.JobLocator;
import org.springframework.batch.core.launch.JobLauncher;

public class QuartzJobLauncher implements Job {
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            JobDataMap jobDataMap = context.getJobDetail().getJobDataMap();
            String jobName = jobDataMap.getString("jobName");
            JobLauncher jobLauncher = (JobLauncher) jobDataMap.get("jobLauncher");
            JobLocator jobLocator = (JobLocator) jobDataMap.get("jobLocator");
            
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            
            jobLauncher.run(jobLocator.getJob(jobName), jobParameters);
        } catch (Exception e) {
            throw new JobExecutionException("Failed to execute job: " + e.getMessage(), e);
        }
    }
}
