package com.ardcdemo.cats.config;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Reads the demo's version from version.txt (packaged into the jar from the
 * repo-root VERSION file by scripts/bump-version.sh), shown in the footer of
 * every page.
 */
@Component
public class AppVersionProvider {

    private final String version;

    public AppVersionProvider(org.springframework.core.io.ResourceLoader resourceLoader) throws IOException {
        Resource resource = resourceLoader.getResource("classpath:version.txt");
        this.version = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
    }

    public String getVersion() {
        return version;
    }
}
