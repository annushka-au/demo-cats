package com.cats.demo.service;

import com.cats.demo.dto.DailyFeedingDTO;
import com.cats.demo.dto.FeedingSummaryDTO;
import com.cats.demo.entity.Researcher;
import com.cats.demo.mapping.CatFoodMapping;
import com.cats.demo.repository.FeedingEntryRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Builds the right-side notification panel's content from
 * notification/feeding-summary-template.properties - "last 24 hours" is
 * read as today's calendar date, since FeedingEntry.feedingDate has no time
 * component (same assumption FeedingFormController's "today" default uses).
 */
@Service
public class NotificationService {

    private static final String TEMPLATE_PATH = "notification/feeding-summary-template.properties";

    private final FeedingEntryRepository feedingEntryRepository;
    private final Properties template;

    public NotificationService(FeedingEntryRepository feedingEntryRepository) {
        this.feedingEntryRepository = feedingEntryRepository;
        this.template = loadTemplate();
    }

    public FeedingSummaryDTO buildFeedingSummary(Researcher researcher) {
        LocalDate today = LocalDate.now();
        List<DailyFeedingDTO> todaysEntries = feedingEntryRepository.search(null, null, today, today);

        Map<String, BigDecimal> gramsByCat = new LinkedHashMap<>();
        Map<String, String> foodByCat = new LinkedHashMap<>();
        for (DailyFeedingDTO entry : todaysEntries) {
            gramsByCat.merge(entry.getCatName(), entry.getGrams(), BigDecimal::add);
            foodByCat.putIfAbsent(entry.getCatName(), entry.getFoodName());
        }

        List<String> fedLines = gramsByCat.entrySet().stream()
                .map(e -> fill(template.getProperty("fedItem"),
                        "cat", e.getKey(),
                        "grams", e.getValue().stripTrailingZeros().toPlainString(),
                        "food", foodByCat.get(e.getKey())))
                .toList();

        List<String> notFedLines = CatFoodMapping.CAT_NAMES.stream()
                .filter(cat -> !gramsByCat.containsKey(cat))
                .map(cat -> fill(template.getProperty("notFedItem"), "cat", cat))
                .toList();

        String greeting = fill(template.getProperty("greeting"), "name", researcher.getFullName(), "date", today.toString());

        return new FeedingSummaryDTO(
                greeting,
                template.getProperty("fedHeader"),
                fedLines,
                template.getProperty("fedEmpty"),
                template.getProperty("notFedHeader"),
                notFedLines,
                template.getProperty("notFedEmpty"));
    }

    /**
     * Formats one cat's "fed" line for the live SSE push (see PostgresFeedingListener),
     * using that cat's running total for today rather than just the one new
     * insert's grams - so a second feeding of an already-fed cat updates the
     * existing line's total instead of the panel showing two separate lines
     * for the same cat (which buildFeedingSummary's full-reload view never
     * would, since it already sums per cat).
     */
    public String formatFedLineForToday(String catName, String foodName) {
        LocalDate today = LocalDate.now();
        BigDecimal totalGrams = feedingEntryRepository.search(catName, null, today, today).stream()
                .map(DailyFeedingDTO::getGrams)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return fill(template.getProperty("fedItem"),
                "cat", catName,
                "grams", totalGrams.stripTrailingZeros().toPlainString(),
                "food", foodName);
    }

    private static String fill(String line, String... keyValuePairs) {
        String result = line;
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            result = result.replace("{" + keyValuePairs[i] + "}", keyValuePairs[i + 1]);
        }
        return result;
    }

    private static Properties loadTemplate() {
        Properties props = new Properties();
        try (InputStream in = NotificationService.class.getClassLoader().getResourceAsStream(TEMPLATE_PATH)) {
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + TEMPLATE_PATH, e);
        }
        return props;
    }
}
