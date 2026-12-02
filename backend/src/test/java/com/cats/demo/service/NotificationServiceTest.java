package com.cats.demo.service;

import com.cats.demo.dto.DailyFeedingDTO;
import com.cats.demo.dto.FeedingSummaryDTO;
import com.cats.demo.entity.Researcher;
import com.cats.demo.repository.FeedingEntryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private FeedingEntryRepository feedingEntryRepository;

    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationService(feedingEntryRepository);
    }

    @Test
    void buildFeedingSummary_splitsCatsIntoFedAndNotFed_withGramsAndGreeting() {
        LocalDate today = LocalDate.now();
        when(feedingEntryRepository.search(null, null, today, today)).thenReturn(List.of(
                new DailyFeedingDTO("Bax", "Tuna", today, new BigDecimal("120.0"), new BigDecimal("12.00")),
                new DailyFeedingDTO("Alisa", "Chicken", today, new BigDecimal("80.0"), new BigDecimal("8.00"))
        ));

        FeedingSummaryDTO summary = notificationService.buildFeedingSummary(new Researcher("Researcher1", "Mia Carter", "hashed"));

        assertThat(summary.getGreeting()).contains("Mia Carter").contains(today.toString());
        assertThat(summary.getFedLines()).containsExactly(
                "Bax ate 120g of Tuna",
                "Alisa ate 80g of Chicken");
        assertThat(summary.getNotFedLines()).containsExactlyInAnyOrder(
                "Sue has not been fed in the last 24 hours.",
                "Shue has not been fed in the last 24 hours.");
    }

    @Test
    void buildFeedingSummary_whenNoCatsFedToday_usesEmptyFedMessageAndListsAllCatsAsNotFed() {
        LocalDate today = LocalDate.now();
        when(feedingEntryRepository.search(null, null, today, today)).thenReturn(List.of());

        FeedingSummaryDTO summary = notificationService.buildFeedingSummary(new Researcher("Researcher2", "Tom Kwirck", "hashed"));

        assertThat(summary.getFedLines()).isEmpty();
        assertThat(summary.getFedEmptyMessage()).isEqualTo("No cats have eaten anything in the last 24 hours.");
        assertThat(summary.getNotFedLines()).hasSize(4);
    }
}
