package com.cats.demo.controller.api;

import com.cats.demo.entity.Researcher;
import com.cats.demo.service.AuthService;
import com.cats.demo.service.FeedingEventBroadcaster;
import com.cats.demo.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Renders fragments/notification-panel.html :: panel server-side and hands
 * the resulting HTML to the React SPA - the same Thymeleaf template that the
 * 4 server-rendered pages th:replace directly, so there is one source of
 * truth for the panel's wording/layout, not a parallel JSX reimplementation.
 */
@Controller
@RequestMapping("/api/notifications")
public class NotificationApiController {

    private final AuthService authService;
    private final NotificationService notificationService;
    private final FeedingEventBroadcaster broadcaster;

    public NotificationApiController(AuthService authService, NotificationService notificationService,
                                      FeedingEventBroadcaster broadcaster) {
        this.authService = authService;
        this.notificationService = notificationService;
        this.broadcaster = broadcaster;
    }

    @Operation(summary = "Right-panel feeding summary for the logged-in researcher, pre-rendered as HTML",
            description = "Requires 'Authorization: Bearer <token>' from /api/auth/login. Returns the same " +
                    "fragments/notification-panel.html :: panel markup the Thymeleaf pages use, reporting - for " +
                    "the last 24 hours (today's date) - which cats have eaten (with grams) and which haven't.")
    @GetMapping(value = "/feeding-summary", produces = MediaType.TEXT_HTML_VALUE)
    public String feedingSummary(@RequestHeader(value = "Authorization", required = false) String authorizationHeader, Model model) {
        String token = authorizationHeader != null && authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7) : authorizationHeader;
        Researcher researcher = authService.resolve(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid token"));
        model.addAttribute("feedingSummary", notificationService.buildFeedingSummary(researcher));
        return "fragments/notification-panel :: panel";
    }

    @Operation(summary = "Live feed of new feedings for the right-side panel",
            description = "Server-Sent Events stream - pushes one 'feeding' event per new feeding_entry row " +
                    "(see PostgresFeedingListener), so the panel can move a cat from not-fed to fed without " +
                    "re-fetching the whole thing. Token is a query param, not a header, because the browser's " +
                    "EventSource API can't send custom request headers.")
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@RequestParam String token) {
        authService.resolve(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or invalid token"));
        return broadcaster.subscribe();
    }
}
