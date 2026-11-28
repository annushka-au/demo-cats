package com.ardcdemo.cats.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes appVersion available to every Thymeleaf page's footer without each controller adding it manually. */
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
}
