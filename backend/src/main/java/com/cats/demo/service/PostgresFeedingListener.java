package com.cats.demo.service;

import com.cats.demo.dto.FeedingEventDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.postgresql.PGConnection;
import org.postgresql.PGNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * LISTENs on the 'feeding_updates' Postgres channel (see FeedingNotifyTriggerSeeder)
 * using a dedicated, non-pooled JDBC connection - LISTEN only has effect for the
 * lifetime of the connection it's issued on, so it can't share HikariCP's pool.
 * Each notification is formatted into a display line via NotificationService and
 * pushed out live to every open /api/notifications/stream SSE connection.
 */
@Component
public class PostgresFeedingListener {

    private static final Logger log = LoggerFactory.getLogger(PostgresFeedingListener.class);
    private static final int POLL_TIMEOUT_MS = 2000;

    private final String url;
    private final String username;
    private final String password;
    private final NotificationService notificationService;
    private final FeedingEventBroadcaster broadcaster;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private volatile boolean running = true;
    private Thread listenerThread;

    public PostgresFeedingListener(@Value("${spring.datasource.url}") String url,
                                    @Value("${spring.datasource.username}") String username,
                                    @Value("${spring.datasource.password}") String password,
                                    NotificationService notificationService,
                                    FeedingEventBroadcaster broadcaster) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.notificationService = notificationService;
        this.broadcaster = broadcaster;
    }

    @PostConstruct
    public void start() {
        listenerThread = new Thread(this::listenLoop, "postgres-feeding-listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    private void listenLoop() {
        while (running) {
            try (Connection connection = DriverManager.getConnection(url, username, password)) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute("LISTEN feeding_updates");
                }
                log.info("Listening on Postgres channel 'feeding_updates'");
                PGConnection pgConnection = connection.unwrap(PGConnection.class);

                while (running && !connection.isClosed()) {
                    PGNotification[] notifications = pgConnection.getNotifications(POLL_TIMEOUT_MS);
                    if (notifications != null) {
                        for (PGNotification notification : notifications) {
                            handle(notification.getParameter());
                        }
                    }
                }
            } catch (SQLException e) {
                if (running) {
                    log.warn("Lost connection to 'feeding_updates' channel, retrying in 5s: {}", e.getMessage());
                    sleep(5000);
                }
            }
        }
    }

    private void handle(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String catName = node.get("catName").asText();
            String foodName = node.get("foodName").asText();
            String line = notificationService.formatFedLineForToday(catName, foodName);
            broadcaster.broadcast(new FeedingEventDTO(catName, line));
        } catch (Exception e) {
            log.warn("Could not process feeding_updates payload '{}': {}", payload, e.getMessage());
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        if (listenerThread != null) {
            listenerThread.interrupt();
        }
    }
}
