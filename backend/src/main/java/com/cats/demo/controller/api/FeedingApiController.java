package com.cats.demo.controller.api;

import com.cats.demo.config.WebRequestUtils;
import com.cats.demo.dto.DailyFeedingDTO;
import com.cats.demo.entity.Researcher;
import com.cats.demo.record.FeedingRequest;
import com.cats.demo.repository.FeedingEntryRepository;
import com.cats.demo.service.AuditLogService;
import com.cats.demo.service.AuthService;
import com.cats.demo.service.FeedingEntryService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/feeding")
public class FeedingApiController {

    private final FeedingEntryRepository feedingEntryRepository;
    private final FeedingEntryService feedingEntryService;
    private final AuthService authService;
    private final AuditLogService auditLogService;

    public FeedingApiController(FeedingEntryRepository feedingEntryRepository, FeedingEntryService feedingEntryService,
                                 AuthService authService, AuditLogService auditLogService) {
        this.feedingEntryRepository = feedingEntryRepository;
        this.feedingEntryService = feedingEntryService;
        this.authService = authService;
        this.auditLogService = auditLogService;
    }

    /**
     * Daily grams + cost per cat for the last N days (default 30 = "last month").
     * Joins feeding_entry with food_price (grams -> cost = grams/1000 * price_per_kg).
     */
    @GetMapping("/last-month")
    public List<DailyFeedingDTO> lastMonth(@RequestParam(defaultValue = "30") int days) {
        LocalDate since = LocalDate.now().minusDays(days - 1L);
        return feedingEntryRepository.findDailyFeedingsSince(since);
    }

    /** Same filter capability as the Thymeleaf feeding history table; sorting/pagination are left to the client. */
    @GetMapping("/search")
    public List<DailyFeedingDTO> search(@RequestParam(required = false) String catName,
                                         @RequestParam(required = false) String foodName,
                                         @RequestParam(required = false) LocalDate from,
                                         @RequestParam(required = false) LocalDate to) {
        return feedingEntryRepository.search(
                blankToNull(catName),
                blankToNull(foodName),
                from != null ? from : LocalDate.of(2000, 1, 1),
                to != null ? to : LocalDate.now());
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    /**
     * JSON equivalent of the Thymeleaf /feeding-form POST - used by the React
     * frontend, which has no server-rendered form to submit. Reuses the same
     * FeedingEntryService so both clients stay consistent. Requires the same
     * Bearer token the notification endpoints do, so the audit log (see
     * AuditLogService) can record which researcher recorded the feeding.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void record(@RequestBody FeedingRequest request,
                        @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                        HttpServletRequest httpRequest) {
        String token = authorizationHeader != null && authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7) : authorizationHeader;
        Researcher researcher = authService.resolve(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid token"));

        feedingEntryService.recordFeeding(
                request.catName(),
                request.grams(),
                request.feedingDate() != null ? request.feedingDate() : LocalDate.now());

        auditLogService.recordFeedingAction(
                researcher.getFullName(), WebRequestUtils.clientIp(httpRequest), request.catName(), request.grams());
    }
}
