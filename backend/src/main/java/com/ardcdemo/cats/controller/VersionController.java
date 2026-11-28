package com.ardcdemo.cats.controller;

import com.ardcdemo.cats.config.AppVersionProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Lets non-Thymeleaf clients (e.g. the React SPA) show the same version as the server-rendered pages' footer. */
@RestController
@RequestMapping("/api/version")
public class VersionController {

    private final AppVersionProvider appVersionProvider;

    public VersionController(AppVersionProvider appVersionProvider) {
        this.appVersionProvider = appVersionProvider;
    }

    @GetMapping
    public Map<String, String> version() {
        return Map.of("version", appVersionProvider.getVersion());
    }
}
