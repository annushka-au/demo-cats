package com.cats.demo.service;

import com.cats.demo.entity.AuditLog;
import com.cats.demo.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Properties;

/**
 * Records one row per auditable researcher action into audit_log (queryable
 * directly via plain SQL - see db/changelog/changes/005-create-audit-log.yaml).
 * Message wording comes from audit/audit-log-template.properties, keyed by
 * action name, so adding another action type later is one more template line
 * plus one more method here - not a new table or rendering mechanism.
 */
@Service
public class AuditLogService {

    public static final String ACTION_RECORD_FEEDING = "RECORD_FEEDING";

    private static final String TEMPLATE_PATH = "audit/audit-log-template.properties";

    private final AuditLogRepository auditLogRepository;
    private final Properties template;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
        this.template = loadTemplate();
    }

    public void recordFeedingAction(String researcherName, String ipAddress, String catName, BigDecimal grams) {
        String message = fill(template.getProperty(ACTION_RECORD_FEEDING),
                "name", researcherName,
                "cat", catName,
                "grams", grams.stripTrailingZeros().toPlainString(),
                "ip", ipAddress);
        auditLogRepository.save(new AuditLog(researcherName, ACTION_RECORD_FEEDING, ipAddress, message, Instant.now()));
    }

    private static String fill(String line, String... keyValuePairs) {
        String result = line;
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            result = result.replace("{" + keyValuePairs[i] + "}", keyValuePairs[i + 1]);
        }
        return result;
    }

    private static Properties loadTemplate() {
        Properties props = new Properties();
        try (InputStream in = AuditLogService.class.getClassLoader().getResourceAsStream(TEMPLATE_PATH)) {
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + TEMPLATE_PATH, e);
        }
        return props;
    }
}
