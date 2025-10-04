package com.inventory.common.infrastructure.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * Central JPA & DataSource configuration.
 * This should be the ONLY place that declares @EnableJpaRepositories.
 */
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = {
        // Auth
        "com.inventory.auth.infrastructure.repository",
        "com.inventory.common.infrastructure.repository",   // ✅ added

        // Inventory module
        "com.inventory.inventory.domain.repository",

        // Master data
        "com.inventory.masterdata.domain.repository",

        // Purchasing
        "com.inventory.purchasing.domain.repository",

        // Sales
        "com.inventory.sales.domain.repository",

        // Reporting (if you have JPA repos there)
        "com.inventory.reporting.domain.repository"
})
@EntityScan(basePackages = {
        "com.inventory.common.domain.entity",
        "com.inventory.auth.domain.entity",
        "com.inventory.inventory.domain.entity",
        "com.inventory.masterdata.domain.entity",
        "com.inventory.purchasing.domain.entity",
        "com.inventory.sales.domain.entity",
        "com.inventory.reporting.domain.entity"
})
public class JpaConfig {

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    public DataSource dataSource() {
        return dataSourceProperties()
                .initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }
}
