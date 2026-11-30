package com.cats.demo.repository;

import com.cats.demo.dto.DailyFeedingDTO;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

import static com.cats.demo.jooq.generated.tables.FeedingEntry.FEEDING_ENTRY;
import static com.cats.demo.jooq.generated.tables.FoodPrice.FOOD_PRICE;

/**
 * jOOQ-backed implementation of the one dynamic "optional filter" query in
 * this project. Spring Data wires this in automatically for
 * FeedingEntryRepository.search(...) via the *Impl naming convention.
 *
 * This replaces the previous JPQL "(:catName IS NULL OR f.catName = :catName)"
 * pattern: jOOQ's typed, composable conditions (DSL.noCondition() for "no
 * filter") read more directly, and FEEDING_ENTRY.CAT_NAME is a generated field
 * checked against the real schema (db/jooq-schema.sql) at compile time,
 * rather than a column name inside a string Hibernate only parses at startup.
 */
@Repository
public class FeedingEntrySearchRepositoryImpl implements FeedingEntrySearchRepository {

    private final DSLContext dsl;

    public FeedingEntrySearchRepositoryImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public List<DailyFeedingDTO> search(String catName, String foodName, LocalDate from, LocalDate to) {
        return dsl.select(FEEDING_ENTRY.CAT_NAME, FOOD_PRICE.FOOD_NAME, FEEDING_ENTRY.FEEDING_DATE,
                        FEEDING_ENTRY.GRAMS, FOOD_PRICE.PRICE_PER_KG)
                .from(FEEDING_ENTRY)
                .join(FOOD_PRICE).on(FEEDING_ENTRY.FOOD_NAME.eq(FOOD_PRICE.FOOD_NAME))
                .where(catName != null ? FEEDING_ENTRY.CAT_NAME.eq(catName) : DSL.noCondition())
                .and(foodName != null ? FOOD_PRICE.FOOD_NAME.eq(foodName) : DSL.noCondition())
                .and(FEEDING_ENTRY.FEEDING_DATE.between(from, to))
                .orderBy(FEEDING_ENTRY.FEEDING_DATE, FEEDING_ENTRY.CAT_NAME)
                .fetch(r -> new DailyFeedingDTO(
                        r.get(FEEDING_ENTRY.CAT_NAME),
                        r.get(FOOD_PRICE.FOOD_NAME),
                        r.get(FEEDING_ENTRY.FEEDING_DATE),
                        r.get(FEEDING_ENTRY.GRAMS),
                        r.get(FOOD_PRICE.PRICE_PER_KG)));
    }
}
