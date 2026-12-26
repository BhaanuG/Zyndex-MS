package com.zyndex.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/** Short-lived, one-use, purpose-bound proof issued only to the client that verified OTP. */
final class LoginOtpProofs {
    private record Proof(String value, Instant expiresAt) {}
    private final ConcurrentHashMap<String, Proof> proofs = new ConcurrentHashMap<>();
    private final Clock clock;

    LoginOtpProofs(Clock clock) { this.clock = clock; }

    String issue(String email, String role) {
        return issue(email, role, "AUTHENTICATION");
    }

    String issue(String email, String role, String purpose) {
        Instant now = clock.instant();
        proofs.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
        String token = UUID.randomUUID().toString();
        proofs.put(key(email, role, purpose), new Proof(token, now.plusSeconds(120)));
        return token;
    }

    boolean consume(String email, String role, String supplied) {
        return consume(email, role, "AUTHENTICATION", supplied);
    }

    boolean consume(String email, String role, String purpose, String supplied) {
        if (supplied == null || supplied.isBlank()) return false;
        AtomicBoolean accepted = new AtomicBoolean();
        proofs.computeIfPresent(key(email, role, purpose), (key, proof) -> {
            if (!proof.expiresAt().isAfter(clock.instant())) return null;
            if (MessageDigest.isEqual(proof.value().getBytes(StandardCharsets.UTF_8),
                    supplied.getBytes(StandardCharsets.UTF_8))) {
                accepted.set(true);
                return null;
            }
            return proof;
        });
        return accepted.get();
    }

    private String key(String email, String role, String purpose) {
        return purpose.toUpperCase(Locale.ROOT) + ":" + role.toLowerCase(Locale.ROOT) + ":" + email.trim().toLowerCase(Locale.ROOT);
    }
}
