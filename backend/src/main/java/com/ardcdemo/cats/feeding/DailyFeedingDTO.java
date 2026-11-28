package com.ardcdemo.cats.feeding;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** One cat, one day: grams eaten and the resulting cost, derived from food_price.price_per_kg. */
public class DailyFeedingDTO {

    private final String catName;
    private final String foodName;
    private final LocalDate feedingDate;
    private final BigDecimal grams;
    private final BigDecimal pricePerKg;
    private final BigDecimal cost;

    public DailyFeedingDTO(String catName, String foodName, LocalDate feedingDate,
                            BigDecimal grams, BigDecimal pricePerKg) {
        this.catName = catName;
        this.foodName = foodName;
        this.feedingDate = feedingDate;
        this.grams = grams;
        this.pricePerKg = pricePerKg;
        this.cost = grams
                .divide(BigDecimal.valueOf(1000), 6, RoundingMode.HALF_UP)
                .multiply(pricePerKg)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public String getCatName() {
        return catName;
    }

    public String getFoodName() {
        return foodName;
    }

    public LocalDate getFeedingDate() {
        return feedingDate;
    }

    public BigDecimal getGrams() {
        return grams;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public BigDecimal getCost() {
        return cost;
    }
}
