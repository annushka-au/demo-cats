package com.cats.demo.repository;

import com.cats.demo.dto.DailyFeedingDTO;
import com.cats.demo.entity.FeedingEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FeedingEntryRepository extends JpaRepository<FeedingEntry, Long>, FeedingEntrySearchRepository {

    @Query("SELECT new com.cats.demo.dto.DailyFeedingDTO(" +
            "f.catName, f.food.foodName, f.feedingDate, f.grams, f.food.pricePerKg) " +
            "FROM FeedingEntry f " +
            "WHERE f.feedingDate >= :since " +
            "ORDER BY f.feedingDate, f.catName")
    List<DailyFeedingDTO> findDailyFeedingsSince(@Param("since") LocalDate since);

    // search(catName, foodName, from, to) comes from FeedingEntrySearchRepository,
    // backed by FeedingEntrySearchRepositoryImpl (jOOQ) - see that class for why.
}
