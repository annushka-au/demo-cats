package com.ardcdemo.cats.feeding;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Which food each cat eats, matching the EATS relationship seeded in Neo4j
 * (Bax->Tuna, Alisa->Chicken, Sue->Salmon, Shue->Beef). Shared by the seeder
 * and the manual feeding-entry form so the two datastores stay consistent.
 */
public final class CatFoodMapping {

    public static final List<String> CAT_NAMES = List.of("Bax", "Alisa", "Sue", "Shue");

    public static final Map<String, String> CAT_TO_FOOD = Map.of(
            "Bax", "Tuna",
            "Alisa", "Chicken",
            "Sue", "Salmon",
            "Shue", "Beef"
    );

    /** Base (list) price per kg before supplier variance - the reference price stored in food_price. */
    public static final Map<String, BigDecimal> BASE_PRICE_PER_KG = Map.of(
            "Chicken", new BigDecimal("8.00"),
            "Beef", new BigDecimal("14.00"),
            "Tuna", new BigDecimal("12.00"),
            "Salmon", new BigDecimal("16.00")
    );

    private CatFoodMapping() {
    }

    public static String foodNameFor(String catName) {
        String food = CAT_TO_FOOD.get(catName);
        if (food == null) {
            throw new IllegalArgumentException("Unknown cat: " + catName);
        }
        return food;
    }
}
