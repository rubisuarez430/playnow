package com.playnow.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Real-time updates with Server-Sent Events (SSE): every open browser keeps one HTTP
 * connection and the server pushes a message as soon as an auction changes.
 */
@Service
public class LiveUpdateService {

    private static final Logger log = LoggerFactory.getLogger(LiveUpdateService.class);
    private static final long TIMEOUT_MS = 30 * 60 * 1000L;
    static final int MAX_SUBSCRIBERS = 500;

    private final Set<SseEmitter> emitters = ConcurrentHashMap.newKeySet();

    /** Opens a new connection. The browser reconnects by itself when it expires. */
    public SseEmitter subscribe() {
        if (emitters.size() >= MAX_SUBSCRIBERS) {
            SseEmitter rejected = new SseEmitter(0L);
            rejected.complete();
            return rejected;
        }
        SseEmitter emitter = new SseEmitter(TIMEOUT_MS);
        emitters.add(emitter);
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));
        send(emitter, SseEmitter.event().name("ready").data(Map.of("subscribers", emitters.size())));
        return emitter;
    }

    /** Sends the change to every browser once the data is saved. */
    @TransactionalEventListener(fallbackExecution = true)
    public void onAuctionChanged(AuctionChangedEvent event) {
        broadcast(SseEmitter.event().name("auction")
                .data(Map.of("auctionId", event.auctionId(), "type", event.type()), MediaType.APPLICATION_JSON));
    }

    /** Keeps the connections alive through proxies that close idle connections. */
    @Scheduled(fixedRate = 25_000)
    public void heartbeat() {
        broadcast(SseEmitter.event().comment("ping"));
    }

    public int subscribers() {
        return emitters.size();
    }

    private void broadcast(SseEmitter.SseEventBuilder event) {
        for (SseEmitter emitter : emitters) {
            send(emitter, event);
        }
    }

    private void send(SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException e) {
            emitters.remove(emitter);
            log.debug("Conexión SSE cerrada: {}", e.getMessage());
        }
    }
}
