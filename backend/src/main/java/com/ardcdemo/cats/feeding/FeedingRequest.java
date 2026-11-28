package com.ardcdemo.cats.feeding;

import java.math.BigDecimal;
import java.time.LocalDate;

/** JSON body for POST /api/feeding - the REST equivalent of the Thymeleaf feeding form submission. */
public record FeedingRequest(String catName, BigDecimal grams, LocalDate feedingDate) {
}
