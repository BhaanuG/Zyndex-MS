package com.zyndex.auth;

import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;

class LoginOtpProofsTest {
    @Test void proofIsBoundToAccountAndRoleAndSingleUse() {
        LoginOtpProofs proofs = new LoginOtpProofs(Clock.systemUTC());
        String proof = proofs.issue("reader@example.test", "user");
        assertFalse(proofs.consume("other@example.test", "user", proof));
        assertFalse(proofs.consume("reader@example.test", "admin", proof));
        assertFalse(proofs.consume("reader@example.test", "user", "wrong-proof"));
        assertTrue(proofs.consume("Reader@example.test", "user", proof));
        assertFalse(proofs.consume("reader@example.test", "user", proof));
    }
    @Test void actionProofsAreBoundToPurposeAndNeverConsumableWithoutPossession() {
        LoginOtpProofs proofs = new LoginOtpProofs(Clock.systemUTC());
        String proof = proofs.issue("reader@example.test", "user", "PASSWORD_RESET");
        assertFalse(proofs.consume("reader@example.test", "user", "PASSWORD_RESET", ""));
        assertFalse(proofs.consume("reader@example.test", "user", "SIGNUP", proof));
        assertFalse(proofs.consume("reader@example.test", "user", proof));
        assertTrue(proofs.consume("reader@example.test", "user", "PASSWORD_RESET", proof));
        assertFalse(proofs.consume("reader@example.test", "user", "PASSWORD_RESET", proof));
    }

    @Test void issuingAgainInvalidatesPriorProof() {
        LoginOtpProofs proofs = new LoginOtpProofs(Clock.fixed(Instant.EPOCH, ZoneOffset.UTC));
        String first = proofs.issue("reader@example.test", "user");
        String second = proofs.issue("reader@example.test", "user");
        assertFalse(proofs.consume("reader@example.test", "user", first));
        assertTrue(proofs.consume("reader@example.test", "user", second));
    }
}
