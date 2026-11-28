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
import java.time.LocalDate;

/**
 * Shared "record one feeding" logic, used both by the manual Thymeleaf form
 * and the scheduled staging-folder file ingestion, so both paths stay consistent.
 */
@Service
public class FeedingEntryService {

    private static final Logger log = LoggerFactory.getLogger(FeedingEntryService.class);

    private final FoodPriceRepository foodPriceRepository;
    private final FeedingEntryRepository feedingEntryRepository;

    public FeedingEntryService(FoodPriceRepository foodPriceRepository, FeedingEntryRepository feedingEntryRepository) {
        this.foodPriceRepository = foodPriceRepository;
        this.feedingEntryRepository = feedingEntryRepository;
    }

    @Transactional("transactionManager")
    public FeedingEntry recordFeeding(String catName, BigDecimal grams, LocalDate feedingDate) {
        String foodName = CatFoodMapping.foodNameFor(catName);
        FoodPrice food = foodPriceRepository.findById(foodName)
                .orElseThrow(() -> new IllegalStateException("Missing food price for " + foodName));

        FeedingEntry entry = feedingEntryRepository.save(new FeedingEntry(catName, food, feedingDate, grams));
        log.info("Recorded feeding: {} ate {}g of {} on {}", catName, grams, foodName, feedingDate);
        return entry;
    }
}
