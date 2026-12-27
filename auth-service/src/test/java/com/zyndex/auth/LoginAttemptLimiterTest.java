package com.zyndex.auth;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptLimiterTest {
    @Test void repeatedAttemptsAcrossAddressesAreThrottledPerAccount() {
        var limiter = new LoginAttemptLimiter(Clock.fixed(Instant.EPOCH, ZoneOffset.UTC));
        for (int i = 0; i < 20; i++) limiter.requireAllowed("account@example.test", "192.0.2." + i);
        assertThrows(ApiException.class, () -> limiter.requireAllowed("account@example.test", "192.0.2.100"));
        assertDoesNotThrow(() -> limiter.requireAllowed("other@example.test", "192.0.2.100"));
    }
    @Test void auditIpIgnoresCallerSuppliedBodyAndUntrustedHeaders() {
        var request = new MockHttpServletRequest();
        request.setRemoteAddr("192.0.2.1");
        request.addHeader("CF-Connecting-IP", "192.0.2.2");
        assertEquals("192.0.2.1", AuthSupport.getClientIp(request, "192.0.2.3"));
        request.addHeader("X-Forwarded-For", "192.0.2.4");
        assertEquals("192.0.2.4", AuthSupport.getClientIp(request, "192.0.2.3"));
    }
}
