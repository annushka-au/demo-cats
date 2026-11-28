package com.ardcdemo.cats.feeding;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One supplier's quoted price for one food on one day. Several suppliers per
 * food form a small simulated supply chain, used to compute "cheapest today".
 */
@Entity
@Table(name = "supplier_price")
public class SupplierPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "food_name", nullable = false)
    private String foodName;

    @Column(name = "supplier_name", nullable = false)
    private String supplierName;

    @Column(name = "price_per_kg", nullable = false)
    private BigDecimal pricePerKg;

    @Column(name = "quoted_date", nullable = false)
    private LocalDate quotedDate;

    public SupplierPrice() {
    }

    public SupplierPrice(String foodName, String supplierName, BigDecimal pricePerKg, LocalDate quotedDate) {
        this.foodName = foodName;
        this.supplierName = supplierName;
        this.pricePerKg = pricePerKg;
        this.quotedDate = quotedDate;
    }

    public Long getId() {
        return id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public void setPricePerKg(BigDecimal pricePerKg) {
        this.pricePerKg = pricePerKg;
    }

    public LocalDate getQuotedDate() {
        return quotedDate;
    }

    public void setQuotedDate(LocalDate quotedDate) {
        this.quotedDate = quotedDate;
    }
}
