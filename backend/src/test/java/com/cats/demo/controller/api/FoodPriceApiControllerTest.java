package com.cats.demo.controller.api;

import com.cats.demo.dto.CheapestFoodDTO;
import com.cats.demo.entity.SupplierPrice;
import com.cats.demo.repository.SupplierPriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FoodPriceApiControllerTest {

    @Mock
    private SupplierPriceRepository supplierPriceRepository;

    @InjectMocks
    private FoodPriceApiController foodPriceController;

    @Test
    void cheapestToday_picksTheMinimumPricedQuote_andItsCat() {
        LocalDate today = LocalDate.now();
        List<SupplierPrice> quotes = List.of(
                new SupplierPrice("Tuna", "Woolworths", new BigDecimal("13.21"), today),
                new SupplierPrice("Chicken", "Local Butcher", new BigDecimal("7.50"), today), // cheapest
                new SupplierPrice("Beef", "Coles", new BigDecimal("15.80"), today)
        );
        when(supplierPriceRepository.findByQuotedDate(today)).thenReturn(quotes);

        CheapestFoodDTO cheapest = foodPriceController.cheapestToday();

        assertThat(cheapest.getFoodName()).isEqualTo("Chicken");
        assertThat(cheapest.getSupplierName()).isEqualTo("Local Butcher");
        assertThat(cheapest.getPricePerKg()).isEqualByComparingTo("7.50");
        assertThat(cheapest.getCatName()).isEqualTo("Alisa"); // CatFoodMapping: Alisa -> Chicken
    }
}
