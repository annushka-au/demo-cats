package com.ardcdemo.cats.feeding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

/**
 * Orchestrates one-time feeding-log seeding on startup (30 days x 4 cats).
 * Retried because the Postgres container's healthcheck can report healthy
 * slightly before it actually accepts connections; the real work lives in
 * {@link FeedingLogSeedingService} so each retry attempt gets its own transaction.
 */
@Component
public class FeedingLogSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(FeedingLogSeeder.class);

    private final FeedingLogRepository feedingLogRepository;
    private final FeedingLogSeedingService feedingLogSeedingService;

    public FeedingLogSeeder(FeedingLogRepository feedingLogRepository,
                             FeedingLogSeedingService feedingLogSeedingService) {
        this.feedingLogRepository = feedingLogRepository;
        this.feedingLogSeedingService = feedingLogSeedingService;
    }

    @Override
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void run(String... args) {
        if (feedingLogRepository.count() > 0) {
            log.info("Feeding log already seeded, skipping");
            return;
        }
        feedingLogSeedingService.seed();
    }
}
