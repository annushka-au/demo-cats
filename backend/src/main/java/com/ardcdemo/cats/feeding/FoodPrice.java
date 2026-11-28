package com.ardcdemo.cats.feeding;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "food_price")
public class FoodPrice {

    @Id
    @Column(name = "food_name")
    private String foodName;

    @Column(name = "price_per_kg", nullable = false)
    private BigDecimal pricePerKg;

    public FoodPrice() {
    }

    public FoodPrice(String foodName, BigDecimal pricePerKg) {
        this.foodName = foodName;
        this.pricePerKg = pricePerKg;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public void setPricePerKg(BigDecimal pricePerKg) {
        this.pricePerKg = pricePerKg;
    }
}
