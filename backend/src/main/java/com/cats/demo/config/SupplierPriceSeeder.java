package com.cats.demo.config;

import com.cats.demo.repository.SupplierPriceRepository;
import com.cats.demo.service.SupplierPriceSeedingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SupplierPriceSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SupplierPriceSeeder.class);

    private final SupplierPriceRepository supplierPriceRepository;
    private final SupplierPriceSeedingService supplierPriceSeedingService;

    public SupplierPriceSeeder(SupplierPriceRepository supplierPriceRepository,
                                SupplierPriceSeedingService supplierPriceSeedingService) {
        this.supplierPriceRepository = supplierPriceRepository;
        this.supplierPriceSeedingService = supplierPriceSeedingService;
    }

    @Override
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void run(String... args) {
        if (!supplierPriceRepository.findByQuotedDate(LocalDate.now()).isEmpty()) {
            log.info("Supplier prices already seeded for today, skipping");
            return;
        }
        supplierPriceSeedingService.seed();
    }
}
