package com.cats.demo.controller.api;

import com.cats.demo.mapping.CatFoodMapping;
import com.cats.demo.dto.CheapestFoodDTO;
import com.cats.demo.entity.SupplierPrice;
import com.cats.demo.repository.SupplierPriceRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/food-price")
public class FoodPriceApiController {

    private final SupplierPriceRepository supplierPriceRepository;

    public FoodPriceApiController(SupplierPriceRepository supplierPriceRepository) {
        this.supplierPriceRepository = supplierPriceRepository;
    }

    @Operation(summary = "Current supplier quotes for one food, today",
            description = "Returns every supplier's quoted price-per-kg for the given food for today's date.")
    @GetMapping("/{foodName}/current")
    public List<SupplierPrice> currentPrice(@PathVariable String foodName) {
        List<SupplierPrice> quotes = supplierPriceRepository.findByFoodNameAndQuotedDate(foodName, LocalDate.now());
        if (quotes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No price quotes for '" + foodName + "' today");
        }
        return quotes;
    }

    @Operation(summary = "Cheapest cat food today",
            description = "Across all 4 cat foods and all suppliers, finds the single cheapest price-per-kg quoted " +
                    "today, and the cat that food belongs to.")
    @GetMapping("/cheapest-today")
    public CheapestFoodDTO cheapestToday() {
        List<SupplierPrice> todaysQuotes = supplierPriceRepository.findByQuotedDate(LocalDate.now());
        if (todaysQuotes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No price quotes seeded for today");
        }

        Map<String, String> foodToCat = CatFoodMapping.CAT_TO_FOOD.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

        SupplierPrice cheapest = todaysQuotes.stream()
                .min(Comparator.comparing(SupplierPrice::getPricePerKg))
                .orElseThrow();

        return new CheapestFoodDTO(
                cheapest.getFoodName(),
                cheapest.getSupplierName(),
                cheapest.getPricePerKg(),
                foodToCat.get(cheapest.getFoodName()));
    }
}
