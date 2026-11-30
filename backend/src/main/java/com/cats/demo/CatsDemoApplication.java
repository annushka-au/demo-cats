package com.cats.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jooq.JooqAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Explicit repository wiring (rather than relying on Spring Boot's
 * auto-configured repository scanning) because this app mixes two Spring
 * Data modules - see TransactionManagerConfig for why that's required.
 * Neo4j and JPA repositories now live together under the single
 * "com.cats.demo.repository" package, so each annotation uses an
 * includeFilter keyed on the repository's base interface
 * (Neo4jRepository vs JpaRepository) to pick out only its own repositories.
 */
// JooqAutoConfiguration is excluded: it wants a single PlatformTransactionManager,
// but this app has two (Neo4j + JPA, see TransactionManagerConfig), and it would
// also create a redundant second DSLContext bean alongside JooqConfig's manual one.
@SpringBootApplication(exclude = JooqAutoConfiguration.class)
@EnableRetry
@EnableScheduling
@EnableNeo4jRepositories(
        basePackages = "com.cats.demo.repository",
        includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = Neo4jRepository.class),
        transactionManagerRef = "neo4jTransactionManager")
@EnableJpaRepositories(
        basePackages = "com.cats.demo.repository",
        includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JpaRepository.class),
        transactionManagerRef = "transactionManager")
public class CatsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatsDemoApplication.class, args);
    }
}
