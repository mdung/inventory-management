package com.inventory.common.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.Job;
import com.inventory.common.application.job.InventoryReconciliationQuartzJob;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobSchedulerService {

    private final SchedulerFactoryBean schedulerFactory;
    private final JobLauncher jobLauncher;
    private final Job inventoryReconciliationJobBean;

    @Transactional
    public void scheduleInventoryReconciliation() throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        
        // Define the job detail - using our custom job class
        JobDetail jobDetail = JobBuilder.newJob(InventoryReconciliationQuartzJob.class)
                .withIdentity("inventoryReconciliation", "inventory")
                .storeDurably()
                .build();

        // Create a trigger that runs every day at 2 AM
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity("inventoryReconciliationTrigger", "inventory")
                .withSchedule(CronScheduleBuilder.dailyAtHourAndMinute(2, 0))
                .build();

        // Schedule the job
        scheduler.scheduleJob(jobDetail, trigger);
        log.info("Scheduled inventory reconciliation job to run daily at 2 AM");
    }

    public void runInventoryReconciliationNow() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            
            jobLauncher.run(inventoryReconciliationJobBean, jobParameters);
            log.info("Started inventory reconciliation job");
        } catch (Exception e) {
            log.error("Failed to start inventory reconciliation job", e);
            throw new RuntimeException("Failed to start inventory reconciliation job", e);
        }
    }

    public void pauseJob(String jobName, String group) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        JobKey jobKey = new JobKey(jobName, group);
        scheduler.pauseJob(jobKey);
        log.info("Paused job: {}.{}", group, jobName);
    }

    public void resumeJob(String jobName, String group) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        JobKey jobKey = new JobKey(jobName, group);
        scheduler.resumeJob(jobKey);
        log.info("Resumed job: {}.{}", group, jobName);
    }

    public void deleteJob(String jobName, String group) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        JobKey jobKey = new JobKey(jobName, group);
        scheduler.deleteJob(jobKey);
        log.info("Deleted job: {}.{}", group, jobName);
    }

    public Date getNextFireTime(String jobName, String group) throws SchedulerException {
        Scheduler scheduler = schedulerFactory.getScheduler();
        TriggerKey triggerKey = new TriggerKey(jobName + "Trigger", group);
        Trigger trigger = scheduler.getTrigger(triggerKey);
        return trigger != null ? trigger.getNextFireTime() : null;
    }
}
