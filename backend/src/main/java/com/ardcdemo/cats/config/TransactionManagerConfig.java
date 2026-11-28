package com.ardcdemo.cats.config;

import jakarta.persistence.EntityManagerFactory;
import org.neo4j.driver.Driver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.core.DatabaseSelectionProvider;
import org.springframework.data.neo4j.core.transaction.Neo4jTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;

/**
 * Combining Spring Data JPA (Postgres) and Spring Data Neo4j in one app breaks
 * Spring Boot's usual auto-configuration: both JpaBaseConfiguration's and
 * Neo4jDataAutoConfiguration's transaction-manager @Bean methods are guarded by
 * "@ConditionalOnMissingBean(PlatformTransactionManager.class)" (a generic
 * check, not type-specific) - so whichever one gets evaluated second backs off
 * entirely once it sees the other already registered a transaction manager of
 * any kind. The result is one manager silently missing, surfacing later as
 * either a NullPointerException inside Neo4jTemplate or a
 * NoSuchBeanDefinitionException for "transactionManager".
 *
 * The fix is to stop relying on either auto-configuration for this and define
 * both managers explicitly ourselves, with the standard bean names each side
 * expects ("transactionManager" for JPA, "neo4jTransactionManager" for Neo4j).
 * CatsDemoApplication then wires each @EnableXRepositories to its own
 * basePackage and explicit transactionManagerRef, so neither falls back to
 * Spring's generic unqualified-@Transactional bean-name convention.
 */
@Configuration
public class TransactionManagerConfig {

    @Bean(name = "neo4jTransactionManager")
    public Neo4jTransactionManager neo4jTransactionManager(Driver driver,
                                                            DatabaseSelectionProvider databaseSelectionProvider) {
        return new Neo4jTransactionManager(driver, databaseSelectionProvider);
    }

    @Bean(name = "transactionManager")
    public JpaTransactionManager transactionManager(EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
