package com.cats.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

/**
 * Creates a Postgres trigger that fires pg_notify('feeding_updates', ...) on
 * every INSERT into feeding_entry - catching the write regardless of which
 * code path produced it (the REST/Thymeleaf feeding form, or the scheduled
 * FeedingFileWatcher CSV import). PostgresFeedingListener is the other half:
 * it LISTENs on this channel and pushes live updates out over SSE.
 */
@Component
public class FeedingNotifyTriggerSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(FeedingNotifyTriggerSeeder.class);

    private final JdbcTemplate jdbcTemplate;

    public FeedingNotifyTriggerSeeder(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Retryable(maxAttempts = 5, backoff = @Backoff(delay = 2000, multiplier = 2))
    public void run(String... args) {
        jdbcTemplate.execute("""
                CREATE OR REPLACE FUNCTION notify_feeding_entry() RETURNS trigger AS $$
                BEGIN
                    PERFORM pg_notify('feeding_updates', json_build_object(
                        'catName', NEW.cat_name,
                        'foodName', NEW.food_name,
                        'grams', NEW.grams,
                        'feedingDate', NEW.feeding_date
                    )::text);
                    RETURN NEW;
                END;
                $$ LANGUAGE plpgsql;
                """);

        jdbcTemplate.execute("DROP TRIGGER IF EXISTS feeding_entry_notify ON feeding_entry;");

        jdbcTemplate.execute("""
                CREATE TRIGGER feeding_entry_notify
                AFTER INSERT ON feeding_entry
                FOR EACH ROW EXECUTE FUNCTION notify_feeding_entry();
                """);

        log.info("feeding_entry_notify trigger ready");
    }
}
