package com.cats.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Makes appVersion and activePage available to every Thymeleaf page without
 * each controller adding them manually. activePage drives the nav's active-tab
 * highlighting (Thymeleaf 3.1+ no longer exposes #request to templates, so the
 * current path has to be resolved here instead and passed in as a variable).
 */
@ControllerAdvice
public class GlobalModelAttributes {

    private final AppVersionProvider appVersionProvider;

    public GlobalModelAttributes(AppVersionProvider appVersionProvider) {
        this.appVersionProvider = appVersionProvider;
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
}
