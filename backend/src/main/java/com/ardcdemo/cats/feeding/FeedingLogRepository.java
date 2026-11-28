package com.ardcdemo.cats.feeding;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FeedingLogRepository extends JpaRepository<FeedingLog, Long> {

    @Query("SELECT new com.ardcdemo.cats.feeding.DailyFeedingDTO(" +
            "f.catName, f.food.foodName, f.feedingDate, f.grams, f.food.pricePerKg) " +
            "FROM FeedingLog f " +
            "WHERE f.feedingDate >= :since " +
            "ORDER BY f.feedingDate, f.catName")
    List<DailyFeedingDTO> findDailyFeedingsSince(@Param("since") LocalDate since);

    /**
     * Database-level filtering (cat, food, date range); sorting and pagination
     * are applied afterwards in FeedingFormController, since the DTO's "cost"
     * field is computed rather than a persisted column and can't be ordered by
     * the database. Pass null for catName/foodName to mean "any".
     */
    @Query("SELECT new com.ardcdemo.cats.feeding.DailyFeedingDTO(" +
            "f.catName, f.food.foodName, f.feedingDate, f.grams, f.food.pricePerKg) " +
            "FROM FeedingLog f " +
            "WHERE (:catName IS NULL OR f.catName = :catName) " +
            "AND (:foodName IS NULL OR f.food.foodName = :foodName) " +
            "AND f.feedingDate BETWEEN :from AND :to")
    List<DailyFeedingDTO> search(@Param("catName") String catName,
                                  @Param("foodName") String foodName,
                                  @Param("from") LocalDate from,
                                  @Param("to") LocalDate to);
}
