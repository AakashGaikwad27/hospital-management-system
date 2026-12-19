package com.healthmanagement.hospitalmanagement.service;

import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service
public class LoginRateLimitService {
    private final Map<String, Deque<Instant>> history = new HashMap<>();
    private final Clock clock;
    public LoginRateLimitService() { this(Clock.systemUTC()); }
    LoginRateLimitService(Clock clock) { this.clock = clock; }
    public synchronized boolean allowRequest(String source) {
        if (source == null || source.isBlank()) return false;
        Instant now = clock.instant();
        Instant cutoff = now.minusSeconds(60);
        if (!history.containsKey(source) && history.size() >= 10000) {
            history.entrySet().removeIf(e -> { prune(e.getValue(), cutoff); return e.getValue().isEmpty(); });
            if (history.size() >= 10000) return false;
        }
        Deque<Instant> attempts = history.computeIfAbsent(source, k -> new ArrayDeque<>());
        prune(attempts, cutoff);
        if (attempts.size() >= 30) return false;
        attempts.addLast(now);
        return true;
    }
    private void prune(Deque<Instant> attempts, Instant cutoff) {
        while (!attempts.isEmpty() && !attempts.peekFirst().isAfter(cutoff)) attempts.removeFirst();
    }
}
