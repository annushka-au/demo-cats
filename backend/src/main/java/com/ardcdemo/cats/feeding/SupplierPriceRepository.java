package com.ardcdemo.cats.feeding;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SupplierPriceRepository extends JpaRepository<SupplierPrice, Long> {

    List<SupplierPrice> findByFoodNameAndQuotedDate(String foodName, LocalDate quotedDate);

    List<SupplierPrice> findByQuotedDate(LocalDate quotedDate);
}
