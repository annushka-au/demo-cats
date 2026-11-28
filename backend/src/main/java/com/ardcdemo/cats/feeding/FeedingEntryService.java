package com.ardcdemo.cats.feeding;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Shared "record one feeding" logic, used both by the manual Thymeleaf form
 * and the scheduled staging-folder file ingestion, so both paths stay consistent.
 */
@Service
public class FeedingEntryService {

    private static final Logger log = LoggerFactory.getLogger(FeedingEntryService.class);

    private final FoodPriceRepository foodPriceRepository;
    private final FeedingLogRepository feedingLogRepository;

    public FeedingEntryService(FoodPriceRepository foodPriceRepository, FeedingLogRepository feedingLogRepository) {
        this.foodPriceRepository = foodPriceRepository;
        this.feedingLogRepository = feedingLogRepository;
    }

    @Transactional("transactionManager")
    public FeedingLog recordFeeding(String catName, BigDecimal grams, LocalDate feedingDate) {
        String foodName = CatFoodMapping.foodNameFor(catName);
        FoodPrice food = foodPriceRepository.findById(foodName)
                .orElseThrow(() -> new IllegalStateException("Missing food price for " + foodName));

        FeedingLog entry = feedingLogRepository.save(new FeedingLog(catName, food, feedingDate, grams));
        log.info("Recorded feeding: {} ate {}g of {} on {}", catName, grams, foodName, feedingDate);
        return entry;
    }
}
