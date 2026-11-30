package com.cats.demo.service;

import com.cats.demo.dto.FeedingEventDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Holds one SseEmitter per open /api/notifications/stream connection and fans out each feeding event to all of them. */
@Service
public class FeedingEventBroadcaster {

    private static final Logger log = LoggerFactory.getLogger(FeedingEventBroadcaster.class);
    private static final long EMITTER_TIMEOUT_MS = 30 * 60 * 1000L;

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(EMITTER_TIMEOUT_MS);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        return emitter;
    }

    public void broadcast(FeedingEventDTO event) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name("feeding").data(event));
            } catch (Exception e) {
                log.debug("Dropping dead SSE emitter: {}", e.getMessage());
                emitters.remove(emitter);
            }
        }
    }
}
