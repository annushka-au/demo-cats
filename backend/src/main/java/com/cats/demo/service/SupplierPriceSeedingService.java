package com.cats.demo.service;

import com.cats.demo.mapping.CatFoodMapping;
import com.cats.demo.entity.SupplierPrice;
import com.cats.demo.repository.SupplierPriceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Seeds a small simulated food-supply chain: 3 suppliers quoting today's
 * price for each of the 4 cat foods, with randomised variance around the
 * base price in {@link CatFoodMapping#BASE_PRICE_PER_KG} so there is
 * a genuine "cheapest today" to compute.
 */
@Service
public class SupplierPriceSeedingService {

    private static final Logger log = LoggerFactory.getLogger(SupplierPriceSeedingService.class);

    private static final List<String> SUPPLIERS = List.of("Woolworths", "Coles", "Local Butcher");

    private final SupplierPriceRepository supplierPriceRepository;

    public SupplierPriceSeedingService(SupplierPriceRepository supplierPriceRepository) {
        this.supplierPriceRepository = supplierPriceRepository;
    }

    @Transactional("transactionManager")
    public void seed() {
        LocalDate today = LocalDate.now();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int rows = 0;

        for (var entry : CatFoodMapping.BASE_PRICE_PER_KG.entrySet()) {
            String foodName = entry.getKey();
            BigDecimal basePrice = entry.getValue();

            for (String supplier : SUPPLIERS) {
                // +/-20% variance per supplier, so prices genuinely differ
                double variance = 0.8 + random.nextDouble(0.4);
                BigDecimal price = basePrice.multiply(BigDecimal.valueOf(variance))
                        .setScale(2, RoundingMode.HALF_UP);
                supplierPriceRepository.save(new SupplierPrice(foodName, supplier, price, today));
                rows++;
            }
        }

        log.info("Seeded supplier prices: {} suppliers x {} foods = {} rows for {}",
                SUPPLIERS.size(), CatFoodMapping.BASE_PRICE_PER_KG.size(), rows, today);
    }
}
