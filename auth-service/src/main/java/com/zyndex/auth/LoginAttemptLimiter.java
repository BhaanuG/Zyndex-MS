package com.zyndex.auth;

import java.time.Clock;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;

/** Per-instance bounded fixed-window login throttling, covering both preview and final login. */
final class LoginAttemptLimiter {
    private static final long WINDOW_MS = Duration.ofMinutes(5).toMillis();
    private static final int ACCOUNT_LIMIT = 20;
    private static final int ADDRESS_LIMIT = 600;
    private static final int MAX_KEYS = 50_000;
    private final Clock clock;
    private final Map<String, Bucket> buckets = new HashMap<>();
    private long nextCleanup;
    private record Bucket(long expiresAt, int attempts) {}
    LoginAttemptLimiter() { this(Clock.systemUTC()); }
    LoginAttemptLimiter(Clock clock) { this.clock = clock; }

    synchronized void requireAllowed(String email, String ip) {
        long now = clock.millis();
        if (now >= nextCleanup) {
            buckets.entrySet().removeIf(e -> e.getValue().expiresAt() <= now);
            nextCleanup = now + 60_000;
        }
        consume("ip:" + ip, ADDRESS_LIMIT, now);
        consume("account:" + email, ACCOUNT_LIMIT, now);
    }

    private void consume(String key, int limit, long now) {
        Bucket bucket = buckets.get(key);
        if (bucket == null || bucket.expiresAt() <= now) {
            if (bucket == null && buckets.size() >= MAX_KEYS) reject();
            buckets.put(key, new Bucket(now + WINDOW_MS, 1));
            return;
        }
        if (bucket.attempts() >= limit) reject();
        buckets.put(key, new Bucket(bucket.expiresAt(), bucket.attempts() + 1));
    }

    private static void reject() {
        throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many login attempts. Please try again in a few minutes.");
    }
}
