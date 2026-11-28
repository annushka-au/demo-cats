package com.ardcdemo.cats;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Explicit repository wiring (rather than relying on Spring Boot's
 * auto-configured repository scanning) because this app mixes two Spring
 * Data modules - see TransactionManagerConfig for why that's required.
 */
@SpringBootApplication
@EnableRetry
@EnableScheduling
@EnableNeo4jRepositories(basePackages = "com.ardcdemo.cats.repository", transactionManagerRef = "neo4jTransactionManager")
@EnableJpaRepositories(basePackages = "com.ardcdemo.cats.feeding", transactionManagerRef = "transactionManager")
public class CatsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatsDemoApplication.class, args);
    }
}
