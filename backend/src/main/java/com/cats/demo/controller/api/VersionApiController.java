package com.cats.demo.controller.api;

import com.cats.demo.config.AppVersionProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Lets non-Thymeleaf clients (e.g. the React SPA) show the same version as the server-rendered pages' footer. */
@RestController
@RequestMapping("/api/version")
public class VersionApiController {

    private final AppVersionProvider appVersionProvider;

    public VersionApiController(AppVersionProvider appVersionProvider) {
        this.appVersionProvider = appVersionProvider;
    }

    @GetMapping
    public Map<String, String> version() {
        return Map.of("version", appVersionProvider.getVersion());
    }
}
