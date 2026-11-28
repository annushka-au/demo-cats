package com.ardcdemo.cats.feeding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Transactional persistence logic for the feeding-log seed data, kept separate
 * from {@link FeedingLogSeeder} so each {@code @Retryable} attempt runs in its
 * own fresh JPA transaction rather than sharing one across retries.
 */
@Service
public class FeedingLogSeedingService {

    private static final Logger log = LoggerFactory.getLogger(FeedingLogSeedingService.class);

    private final FoodPriceRepository foodPriceRepository;
    private final FeedingLogRepository feedingLogRepository;

    public FeedingLogSeedingService(FoodPriceRepository foodPriceRepository,
                                     FeedingLogRepository feedingLogRepository) {
        this.foodPriceRepository = foodPriceRepository;
        this.feedingLogRepository = feedingLogRepository;
    }

    @Transactional("transactionManager")
    public void seed() {
        for (Map.Entry<String, BigDecimal> entry : CatFoodMapping.BASE_PRICE_PER_KG.entrySet()) {
            foodPriceRepository.save(new FoodPrice(entry.getKey(), entry.getValue()));
        }

        LocalDate today = LocalDate.now();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int rows = 0;

        for (int daysAgo = 29; daysAgo >= 0; daysAgo--) {
            LocalDate date = today.minusDays(daysAgo);
            for (Map.Entry<String, String> catFood : CatFoodMapping.CAT_TO_FOOD.entrySet()) {
                String catName = catFood.getKey();
                String foodName = catFood.getValue();
                FoodPrice food = foodPriceRepository.findById(foodName)
                        .orElseThrow(() -> new IllegalStateException("Missing food price for " + foodName));

                double grams = 80 + random.nextDouble(70); // 80-150g per day
                feedingLogRepository.save(new FeedingLog(
                        catName, food, date, BigDecimal.valueOf(grams).setScale(1, RoundingMode.HALF_UP)));
                rows++;
            }
        }

        log.info("Seeded feeding log: {} food prices, {} feeding-log rows (30 days x 4 cats)",
                CatFoodMapping.BASE_PRICE_PER_KG.size(), rows);
    }
}
