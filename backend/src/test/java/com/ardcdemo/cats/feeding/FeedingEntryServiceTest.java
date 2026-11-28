package com.ardcdemo.cats.feeding;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedingEntryServiceTest {

    @Mock
    private FoodPriceRepository foodPriceRepository;

    @Mock
    private FeedingLogRepository feedingLogRepository;

    @InjectMocks
    private FeedingEntryService feedingEntryService;

    @Test
    void recordFeeding_looksUpTheCatsFoodPrice_andSavesTheEntry() {
        FoodPrice tuna = new FoodPrice("Tuna", new BigDecimal("12.00"));
        when(foodPriceRepository.findById("Tuna")).thenReturn(Optional.of(tuna));
        when(feedingLogRepository.save(any(FeedingLog.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FeedingLog result = feedingEntryService.recordFeeding("Bax", new BigDecimal("120.5"), LocalDate.of(2026, 11, 28));

        assertThat(result.getCatName()).isEqualTo("Bax");
        assertThat(result.getGrams()).isEqualByComparingTo("120.5");
        assertThat(result.getFeedingDate()).isEqualTo(LocalDate.of(2026, 11, 28));
        assertThat(result.getFood()).isSameAs(tuna);

        ArgumentCaptor<FeedingLog> captor = ArgumentCaptor.forClass(FeedingLog.class);
        verify(feedingLogRepository).save(captor.capture());
        assertThat(captor.getValue().getFood().getFoodName()).isEqualTo("Tuna");
    }
}
