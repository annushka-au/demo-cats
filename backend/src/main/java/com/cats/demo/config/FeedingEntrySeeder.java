package com.cats.demo.config;

import com.cats.demo.repository.FeedingEntryRepository;
import com.cats.demo.service.FeedingEntrySeedingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

/**
 * Orchestrates one-time feeding-entry seeding on startup (30 days x 4 cats).
 * Retried because the Postgres container's healthcheck can report healthy
 * slightly before it actually accepts connections; the real work lives in
 * {@link FeedingEntrySeedingService} so each retry attempt gets its own transaction.
 */
@Component
public class FeedingEntrySeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(FeedingEntrySeeder.class);

    private final FeedingEntryRepository feedingEntryRepository;
    private final FeedingEntrySeedingService feedingEntrySeedingService;

    public FeedingEntrySeeder(FeedingEntryRepository feedingEntryRepository,
                               FeedingEntrySeedingService feedingEntrySeedingService) {
        this.feedingEntryRepository = feedingEntryRepository;
        this.feedingEntrySeedingService = feedingEntrySeedingService;
    }

    @Override
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void run(String... args) {
        if (feedingEntryRepository.count() > 0) {
            log.info("Feeding entries already seeded, skipping");
            return;
        }
        feedingEntrySeedingService.seed();
    }
}
