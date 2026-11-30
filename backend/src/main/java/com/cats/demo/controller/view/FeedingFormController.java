package com.cats.demo.controller.view;

import com.cats.demo.config.GlobalModelAttributes;
import com.cats.demo.config.WebRequestUtils;
import com.cats.demo.mapping.CatFoodMapping;
import com.cats.demo.dto.DailyFeedingDTO;
import com.cats.demo.repository.FeedingEntryRepository;
import com.cats.demo.service.AuditLogService;
import com.cats.demo.service.AuthService;
import com.cats.demo.service.FeedingEntryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

/** Manual "record a feeding" form, plus a filterable/sortable/paginated feeding history table. */
@Controller
public class FeedingFormController {

    private static final LocalDate EARLIEST_POSSIBLE_DATE = LocalDate.of(2000, 1, 1);

    private final FeedingEntryService feedingEntryService;
    private final FeedingEntryRepository feedingEntryRepository;
    private final AuthService authService;
    private final AuditLogService auditLogService;

    public FeedingFormController(FeedingEntryService feedingEntryService, FeedingEntryRepository feedingEntryRepository,
                                  AuthService authService, AuditLogService auditLogService) {
        this.feedingEntryService = feedingEntryService;
        this.feedingEntryRepository = feedingEntryRepository;
        this.authService = authService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/feeding-form")
    public String form(Model model,
                        @RequestParam(required = false) String catFilter,
                        @RequestParam(required = false) String foodFilter,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                        @RequestParam(defaultValue = "feedingDate") String sort,
                        @RequestParam(defaultValue = "desc") String dir,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size) {

        List<DailyFeedingDTO> filtered = feedingEntryRepository.search(
                blankToNull(catFilter),
                blankToNull(foodFilter),
                from != null ? from : EARLIEST_POSSIBLE_DATE,
                to != null ? to : LocalDate.now());

        Comparator<DailyFeedingDTO> comparator = comparatorFor(sort);
        if ("desc".equalsIgnoreCase(dir)) {
            comparator = comparator.reversed();
        }
        filtered.sort(comparator);

        int totalItems = filtered.size();
        int totalPages = Math.max(1, (int) Math.ceil(totalItems / (double) size));
        int safePage = Math.min(Math.max(page, 0), totalPages - 1);
        List<DailyFeedingDTO> pageItems = filtered.stream()
                .skip((long) safePage * size)
                .limit(size)
                .toList();

        model.addAttribute("catNames", CatFoodMapping.CAT_NAMES);
        model.addAttribute("foodNames", List.copyOf(new LinkedHashSet<>(CatFoodMapping.CAT_TO_FOOD.values())));
        model.addAttribute("today", LocalDate.now());

        model.addAttribute("history", pageItems);
        model.addAttribute("page", safePage);
        model.addAttribute("size", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("catFilter", catFilter);
        model.addAttribute("foodFilter", foodFilter);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "feeding-form";
    }

    @PostMapping("/feeding-form")
    public String submit(@RequestParam String catName,
                          @RequestParam BigDecimal grams,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate feedingDate,
                          HttpServletRequest request) {
        feedingEntryService.recordFeeding(catName, grams, feedingDate != null ? feedingDate : LocalDate.now());

        WebRequestUtils.cookieValue(request, GlobalModelAttributes.JWT_COOKIE_NAME)
                .flatMap(authService::resolve)
                .ifPresent(researcher -> auditLogService.recordFeedingAction(
                        researcher.getFullName(), WebRequestUtils.clientIp(request), catName, grams));

        return "redirect:/feeding-form";
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    private Comparator<DailyFeedingDTO> comparatorFor(String field) {
        return switch (field) {
            case "catName" -> Comparator.comparing(DailyFeedingDTO::getCatName);
            case "foodName" -> Comparator.comparing(DailyFeedingDTO::getFoodName);
            case "grams" -> Comparator.comparing(DailyFeedingDTO::getGrams);
            case "cost" -> Comparator.comparing(DailyFeedingDTO::getCost);
            default -> Comparator.comparing(DailyFeedingDTO::getFeedingDate);
        };
    }
}
