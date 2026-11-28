package com.ardcdemo.cats.feeding;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodPriceRepository extends JpaRepository<FoodPrice, String> {
}
