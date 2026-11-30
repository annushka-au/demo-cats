package com.cats.demo.repository;

import com.cats.demo.dto.DailyFeedingDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Split out from FeedingEntryRepository (Spring Data's "custom implementation"
 * convention: an extra interface + an *Impl class, picked up automatically by
 * name) so this one dynamic "optional filter" query can be backed by jOOQ
 * instead of JPQL - see FeedingEntrySearchRepositoryImpl for why.
 */
public interface FeedingEntrySearchRepository {

    List<DailyFeedingDTO> search(String catName, String foodName, LocalDate from, LocalDate to);
}
