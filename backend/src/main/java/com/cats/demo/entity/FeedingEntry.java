package com.cats.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "feeding_entry")
public class FeedingEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cat_name", nullable = false)
    private String catName;

    @ManyToOne
    @JoinColumn(name = "food_name", referencedColumnName = "food_name", nullable = false)
    private FoodPrice food;

    @Column(name = "feeding_date", nullable = false)
    private LocalDate feedingDate;

    @Column(nullable = false)
    private BigDecimal grams;

    public FeedingEntry() {
    }

    public FeedingEntry(String catName, FoodPrice food, LocalDate feedingDate, BigDecimal grams) {
        this.catName = catName;
        this.food = food;
        this.feedingDate = feedingDate;
        this.grams = grams;
    }

    public Long getId() {
        return id;
    }

    public String getCatName() {
        return catName;
    }

    public void setCatName(String catName) {
        this.catName = catName;
    }

    public FoodPrice getFood() {
        return food;
    }

    public void setFood(FoodPrice food) {
        this.food = food;
    }

    public LocalDate getFeedingDate() {
        return feedingDate;
    }

    public void setFeedingDate(LocalDate feedingDate) {
        this.feedingDate = feedingDate;
    }

    public BigDecimal getGrams() {
        return grams;
    }

    public void setGrams(BigDecimal grams) {
        this.grams = grams;
    }
}
