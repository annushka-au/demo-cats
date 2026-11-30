package com.cats.demo.service;

import com.cats.demo.mapping.CatFoodMapping;
import com.cats.demo.entity.FeedingEntry;
import com.cats.demo.entity.FoodPrice;
import com.cats.demo.repository.FeedingEntryRepository;
import com.cats.demo.repository.FoodPriceRepository;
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
 * Transactional persistence logic for the feeding-entry seed data, kept separate
 * from {@link com.cats.demo.config.FeedingEntrySeeder} so each {@code @Retryable}
 * attempt runs in its own fresh JPA transaction rather than sharing one across retries.
 */
@Service
public class FeedingEntrySeedingService {

    private static final Logger log = LoggerFactory.getLogger(FeedingEntrySeedingService.class);

    private final FoodPriceRepository foodPriceRepository;
    private final FeedingEntryRepository feedingEntryRepository;

    public FeedingEntrySeedingService(FoodPriceRepository foodPriceRepository,
                                       FeedingEntryRepository feedingEntryRepository) {
        this.foodPriceRepository = foodPriceRepository;
        this.feedingEntryRepository = feedingEntryRepository;
    }

    @Transactional("transactionManager")
    public void seed() {
        for (Map.Entry<String, BigDecimal> entry : CatFoodMapping.BASE_PRICE_PER_KG.entrySet()) {
            foodPriceRepository.save(new FoodPrice(entry.getKey(), entry.getValue()));
        }

        LocalDate today = LocalDate.now();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int rows = 0;

        // Starts at 1, not 0: today is deliberately left with zero entries, so
        // a fresh seed demonstrates the notification panel's "not fed yet"
        // state cleanly instead of every cat already showing as fed on first boot.
        for (int daysAgo = 29; daysAgo >= 1; daysAgo--) {
            LocalDate date = today.minusDays(daysAgo);
            for (Map.Entry<String, String> catFood : CatFoodMapping.CAT_TO_FOOD.entrySet()) {
                String catName = catFood.getKey();
                String foodName = catFood.getValue();
                FoodPrice food = foodPriceRepository.findById(foodName)
                        .orElseThrow(() -> new IllegalStateException("Missing food price for " + foodName));

                double grams = 80 + random.nextDouble(70); // 80-150g per day
                feedingEntryRepository.save(new FeedingEntry(
                        catName, food, date, BigDecimal.valueOf(grams).setScale(1, RoundingMode.HALF_UP)));
                rows++;
            }
        }

        log.info("Seeded feeding entries: {} food prices, {} feeding-entry rows (29 days x 4 cats, today left empty)",
                CatFoodMapping.BASE_PRICE_PER_KG.size(), rows);
    }
}
