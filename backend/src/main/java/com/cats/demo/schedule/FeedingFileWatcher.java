package com.cats.demo.schedule;

import com.cats.demo.service.FeedingEntryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;

/**
 * Picks up CSV files dropped into a staging folder and records each row as a
 * feeding entry, using the same {@link FeedingEntryService} as the manual form.
 *
 * Expected format (same 3 fields as the manual form), one entry per line,
 * optional header row:
 * <pre>
 * catName,grams,feedingDate
 * Bax,120.5,2026-11-28
 * Alisa,95,2026-11-28
 * </pre>
 * Successfully processed files are moved to {@code <stagingDir>/processed}.
 * Files that fail entirely are moved to {@code <stagingDir>/failed}; individual
 * bad rows are logged and skipped without failing the rest of the file.
 */
@Component
public class FeedingFileWatcher {

    private static final Logger log = LoggerFactory.getLogger(FeedingFileWatcher.class);

    private final FeedingEntryService feedingEntryService;
    private final Path stagingDir;
    private final Path processedDir;
    private final Path failedDir;

    public FeedingFileWatcher(FeedingEntryService feedingEntryService,
                               @Value("${app.staging.dir:/app/staging}") String stagingDir) {
        this.feedingEntryService = feedingEntryService;
        this.stagingDir = Path.of(stagingDir);
        this.processedDir = this.stagingDir.resolve("processed");
        this.failedDir = this.stagingDir.resolve("failed");
    }

    @Scheduled(fixedDelayString = "${app.staging.scan-interval-ms:10000}")
    public void scanStagingFolder() {
        try {
            Files.createDirectories(stagingDir);
            Files.createDirectories(processedDir);
            Files.createDirectories(failedDir);
        } catch (IOException e) {
            log.error("Could not create staging directories under {}", stagingDir, e);
            return;
        }

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(stagingDir, "*.csv")) {
            for (Path file : stream) {
                processFile(file);
            }
        } catch (IOException e) {
            log.error("Failed to list staging directory {}", stagingDir, e);
        }
    }

    private void processFile(Path file) {
        try {
            List<String> lines = Files.readAllLines(file);
            int processed = 0;
            int failed = 0;

            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.equalsIgnoreCase("catName,grams,feedingDate")) {
                    continue;
                }
                try {
                    processLine(trimmed);
                    processed++;
                } catch (Exception e) {
                    failed++;
                    log.error("Skipping bad row in {}: '{}'", file.getFileName(), trimmed, e);
                }
            }

            log.info("Processed staging file {}: {} rows saved, {} rows skipped", file.getFileName(), processed, failed);
            Files.move(file, processedDir.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            log.error("Failed to process staging file {}, moving to failed/", file.getFileName(), e);
            try {
                Files.move(file, failedDir.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException moveFailure) {
                log.error("Could not move failed file {} out of staging", file.getFileName(), moveFailure);
            }
        }
    }

    private void processLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected 3 columns (catName,grams,feedingDate), got: " + line);
        }
        String catName = parts[0].trim();
        BigDecimal grams = new BigDecimal(parts[1].trim());
        LocalDate feedingDate = LocalDate.parse(parts[2].trim());
        feedingEntryService.recordFeeding(catName, grams, feedingDate);
    }
}
