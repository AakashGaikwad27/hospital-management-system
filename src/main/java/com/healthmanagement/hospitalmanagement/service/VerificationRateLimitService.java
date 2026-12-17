package com.healthmanagement.hospitalmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

@Service
public class VerificationRateLimitService {

    private final Map<String, Deque<Instant>> requestHistory =
            new HashMap<>();

    private static final Duration WINDOW =
            Duration.ofHours(1);

    private static final int MAX_TRACKED_SOURCES = 10000;

    @Value("${app.verification.max-source-requests-per-hour}")
    private int maxRequestsPerHour;

    public synchronized boolean allowRequest(String source) {

        if (source == null || source.isBlank()) {
            return false;
        }

        Instant now = Instant.now();

        Instant cutoff = now.minus(WINDOW);

        if (!requestHistory.containsKey(source)
                && requestHistory.size() >= MAX_TRACKED_SOURCES) {

            removeExpiredEntries(cutoff);

            if (requestHistory.size() >= MAX_TRACKED_SOURCES) {
                return false;
            }
        }

        Deque<Instant> requests = requestHistory.computeIfAbsent(
                source,
                key -> new ArrayDeque<>()
        );

        removeExpiredRequests(requests, cutoff);

        if (requests.size() >= maxRequestsPerHour) {
            return false;
        }

        requests.addLast(now);

        return true;
    }

    private void removeExpiredRequests(
            Deque<Instant> requests,
            Instant cutoff
    ) {

        while (!requests.isEmpty()
                && !requests.peekFirst().isAfter(cutoff)) {

            requests.removeFirst();
        }
    }

    private void removeExpiredEntries(Instant cutoff) {

        requestHistory.entrySet().removeIf(entry -> {

            removeExpiredRequests(entry.getValue(), cutoff);

            return entry.getValue().isEmpty();
        });
    }
}