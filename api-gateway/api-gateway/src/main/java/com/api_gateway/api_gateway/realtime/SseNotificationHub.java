package com.api_gateway.api_gateway.realtime;

import com.api_gateway.api_gateway.dto.BroadcastAckDto;
import com.api_gateway.api_gateway.dto.IncidentNotificationDto;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class SseNotificationHub {

    private static final Logger log = LoggerFactory.getLogger(SseNotificationHub.class);
    private static final int MAX_RECENT_EVENTS = 50;
    private static final long EMITTER_TIMEOUT_MS = 30 * 60 * 1000L;

    private record Subscriber(SseEmitter emitter, String patientIdFilter) {
        boolean matches(String patientId) {
            return patientIdFilter == null || patientIdFilter.isBlank() || patientIdFilter.equals(patientId);
        }
    }

    private final List<Subscriber> subscribers = new CopyOnWriteArrayList<>();
    private final Deque<IncidentNotificationDto> recentNotifications = new ArrayDeque<>();

    public SseEmitter subscribe(String patientIdFilter) {
        SseEmitter emitter = new SseEmitter(EMITTER_TIMEOUT_MS);
        Subscriber subscriber = new Subscriber(emitter, patientIdFilter);
        subscribers.add(subscriber);

        emitter.onCompletion(() -> subscribers.remove(subscriber));
        emitter.onTimeout(() -> {
            subscribers.remove(subscriber);
            emitter.complete();
        });
        emitter.onError(ex -> subscribers.remove(subscriber));

        try {
            emitter.send(SseEmitter.event()
                    .name("connected")
                    .data(Map.of(
                            "status", "CONNECTED",
                            "patientFilter", patientIdFilter == null ? "ALL" : patientIdFilter,
                            "timestamp", Instant.now().toString()
                    )));
        } catch (IOException ex) {
            subscribers.remove(subscriber);
            emitter.completeWithError(ex);
        }

        return emitter;
    }

    public BroadcastAckDto broadcast(IncidentNotificationDto rawNotification) {
        IncidentNotificationDto notification = rawNotification.withDefaultTimestamp();
        storeRecent(notification);

        List<Subscriber> deadSubscribers = new ArrayList<>();
        int deliveredCount = 0;

        for (Subscriber subscriber : subscribers) {
            if (!subscriber.matches(notification.patientId())) {
                continue;
            }
            try {
                subscriber.emitter().send(SseEmitter.event()
                        .id(notification.incidentId() != null ? notification.incidentId() : notification.timestamp())
                        .name("incident-report")
                        .data(notification));
                deliveredCount++;
            } catch (IOException | IllegalStateException ex) {
                log.debug("Suppression d'un abonne SSE deconnecte : {}", ex.getMessage());
                deadSubscribers.add(subscriber);
                subscriber.emitter().complete();
            }
        }

        if (!deadSubscribers.isEmpty()) {
            subscribers.removeAll(deadSubscribers);
        }

        return new BroadcastAckDto(true, subscribers.size());
    }

    public List<IncidentNotificationDto> getRecent(String patientIdFilter) {
        synchronized (recentNotifications) {
            return recentNotifications.stream()
                    .filter(n -> patientIdFilter == null || patientIdFilter.isBlank() || patientIdFilter.equals(n.patientId()))
                    .toList();
        }
    }

    public int getActiveClientCount() {
        return subscribers.size();
    }

    @PreDestroy
    public void completeAll() {
        for (Subscriber subscriber : subscribers) {
            try {
                subscriber.emitter().complete();
            } catch (Exception ignored) {
            }
        }
        subscribers.clear();
    }

    private void storeRecent(IncidentNotificationDto notification) {
        synchronized (recentNotifications) {
            recentNotifications.addFirst(notification);
            while (recentNotifications.size() > MAX_RECENT_EVENTS) {
                recentNotifications.removeLast();
            }
        }
    }
}
