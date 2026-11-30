package com.cats.demo.config;

import com.cats.demo.dto.FeedingSummaryDTO;
import com.cats.demo.entity.Researcher;
import com.cats.demo.service.AuthService;
import com.cats.demo.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Makes appVersion, activePage, currentResearcher and feedingSummary available
 * to every Thymeleaf page without each controller adding them manually.
 * activePage drives the nav's active-tab highlighting (Thymeleaf 3.1+ no
 * longer exposes #request to templates, so the current path has to be
 * resolved here instead and passed in as a variable). currentResearcher is
 * resolved from the cats_jwt cookie set by LoginViewController - LoginInterceptor
 * has already redirected unauthenticated requests to /login before this runs,
 * so it's only null on /login itself.
 */
@ControllerAdvice
public class GlobalModelAttributes {

    public static final String JWT_COOKIE_NAME = "cats_jwt";

    private final AppVersionProvider appVersionProvider;
    private final AuthService authService;
    private final NotificationService notificationService;

    public GlobalModelAttributes(AppVersionProvider appVersionProvider, AuthService authService,
                                  NotificationService notificationService) {
        this.appVersionProvider = appVersionProvider;
        this.authService = authService;
        this.notificationService = notificationService;
    }

    @ModelAttribute("appVersion")
    public String appVersion() {
        return appVersionProvider.getVersion();
    }

    @ModelAttribute("activePage")
    public String activePage(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.equals("/")) return "cats";
        if (path.equals("/food-view")) return "food";
        if (path.startsWith("/graph-view")) return "graph";
        if (path.startsWith("/feeding-form")) return "feeding";
        return "";
    }

    @ModelAttribute("currentResearcher")
    public Researcher currentResearcher(HttpServletRequest request) {
        return WebRequestUtils.cookieValue(request, JWT_COOKIE_NAME)
                .flatMap(authService::resolve)
                .orElse(null);
    }

    @ModelAttribute("feedingSummary")
    public FeedingSummaryDTO feedingSummary(HttpServletRequest request) {
        Researcher researcher = currentResearcher(request);
        return researcher != null ? notificationService.buildFeedingSummary(researcher) : null;
    }
}
