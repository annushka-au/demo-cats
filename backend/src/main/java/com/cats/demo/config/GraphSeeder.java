package com.cats.demo.config;

import com.cats.demo.repository.CatRepository;
import com.cats.demo.service.GraphSeedingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

/**
 * Orchestrates one-time graph seeding on startup. Retried because the Neo4j
 * container's healthcheck can report healthy slightly before the bolt port
 * actually accepts queries; the real work lives in {@link GraphSeedingService}
 * so each retry attempt gets its own transaction.
 */
@Component
public class GraphSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(GraphSeeder.class);

    private final CatRepository catRepository;
    private final GraphSeedingService graphSeedingService;

    public GraphSeeder(CatRepository catRepository, GraphSeedingService graphSeedingService) {
        this.catRepository = catRepository;
        this.graphSeedingService = graphSeedingService;
    }

    @Override
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void run(String... args) {
        if (catRepository.count() > 0) {
            log.info("Graph already seeded, skipping");
            return;
        }
        graphSeedingService.seed();
    }
}
