package com.ardcdemo.cats.feeding;

import java.math.BigDecimal;

/** The cheapest supplier quote for one food today, plus which cat eats it. */
public class CheapestFoodDTO {

    private final String foodName;
    private final String supplierName;
    private final BigDecimal pricePerKg;
    private final String catName;

    public CheapestFoodDTO(String foodName, String supplierName, BigDecimal pricePerKg, String catName) {
        this.foodName = foodName;
        this.supplierName = supplierName;
        this.pricePerKg = pricePerKg;
        this.catName = catName;
    }

    public String getFoodName() {
        return foodName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public String getCatName() {
        return catName;
    }
}
