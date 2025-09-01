package com.inventory.inventory.application.job;

import com.inventory.inventory.domain.entity.InventoryItem;
import com.inventory.inventory.domain.repository.InventoryItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class InventoryReconciliationJob {

    private final InventoryItemRepository inventoryItemRepository;
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;

    @Bean
    public Job reconcileInventoryJob() {
        return new JobBuilder("reconcileInventoryJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(reconcileInventoryStep())
                .build();
    }

    @Bean
    public Step reconcileInventoryStep() {
        return new StepBuilder("reconcileInventoryStep", jobRepository)
                .<InventoryItem, InventoryItem>chunk(100, transactionManager)
                .reader(inventoryItemReader())
                .processor(inventoryItemProcessor())
                .writer(inventoryItemWriter())
                .build();
    }

    @Bean
    public ItemReader<InventoryItem> inventoryItemReader() {
        RepositoryItemReader<InventoryItem> reader = new RepositoryItemReader<>();
        reader.setRepository(inventoryItemRepository);
        reader.setMethodName("findAll");
        
        Map<String, Sort.Direction> sorts = new HashMap<>();
        sorts.put("id", Sort.Direction.ASC);
        reader.setSort(sorts);
        
        return reader;
    }

    @Bean
    public ItemProcessor<InventoryItem, InventoryItem> inventoryItemProcessor() {
        return item -> {
            // Add reconciliation logic here
            log.debug("Processing inventory item: {}", item.getId());
            return item;
        };
    }

    @Bean
    public ItemWriter<InventoryItem> inventoryItemWriter() {
        return items -> {
            log.info("Writing {} inventory items", items.size());
            inventoryItemRepository.saveAll(items);
        };
    }
}
