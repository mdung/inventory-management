package com.inventory.common.infrastructure.config;

import org.quartz.*;
import org.springframework.batch.core.configuration.JobLocator;
import org.springframework.batch.core.configuration.JobRegistry;

import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;
import com.inventory.common.application.job.InventoryReconciliationQuartzJob;

@Configuration
public class QuartzConfig {

    // Injected via SpringBeanJobFactory into job instances; no direct wiring here to avoid cycles
    @Autowired(required = false)
    private JobLauncher jobLauncher;

    // Removed duplicate jobRegistryBeanPostProcessor bean - Spring Boot provides this automatically

    @Bean
    public JobDetail inventoryReconciliationJobDetail() {
        return JobBuilder.newJob(InventoryReconciliationQuartzJob.class)
                .withIdentity("inventoryReconciliationJob", "inventoryJobs")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger inventoryReconciliationTrigger() {
        SimpleScheduleBuilder scheduleBuilder = SimpleScheduleBuilder.simpleSchedule()
                .withIntervalInHours(24) // Run daily
                .repeatForever();

        return TriggerBuilder.newTrigger()
                .forJob(inventoryReconciliationJobDetail())
                .withIdentity("inventoryReconciliationTrigger", "inventoryTriggers")
                .withSchedule(scheduleBuilder)
                .build();
    }

    @Bean
    public SchedulerFactoryBean schedulerFactoryBean() {
        SchedulerFactoryBean scheduler = new SchedulerFactoryBean();
        scheduler.setJobFactory(springBeanJobFactory());
        scheduler.setJobDetails(inventoryReconciliationJobDetail());
        scheduler.setTriggers(inventoryReconciliationTrigger());
        return scheduler;
    }

    @Bean
    public SpringBeanJobFactory springBeanJobFactory() {
        return new SpringBeanJobFactory();
    }
}
