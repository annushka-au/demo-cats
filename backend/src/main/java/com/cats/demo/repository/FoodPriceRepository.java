package com.cats.demo.repository;

import com.cats.demo.entity.FoodPrice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodPriceRepository extends JpaRepository<FoodPrice, String> {
}
