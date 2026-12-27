package com.zyndex.auth;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LogoutRevocationTest {
    @Test void logoutRevokesJwtAtAccountBeforeReportingSuccess() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AuthSupport auth = mock(AuthSupport.class);
        var request = new MockHttpServletRequest();
        when(auth.requireUser(request)).thenReturn(Map.of("id", 42L, "email", "fixture@example.test"));
        when(jdbc.update(contains("session_token_version = session_token_version + 1"), eq(42L))).thenReturn(1);
        var controller = new AuthController(jdbc, auth, null, null);
        assertEquals("Logged out successfully.", controller.logout(request, Map.of()).get("message"));
        verify(jdbc).update(contains("session_token_version = session_token_version + 1"), eq(42L));
    }

    @Test void logoutDoesNotClaimSuccessWhenRevocationFails() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AuthSupport auth = mock(AuthSupport.class);
        var request = new MockHttpServletRequest();
        when(auth.requireUser(request)).thenReturn(Map.of("id", 42L, "email", "fixture@example.test"));
        var controller = new AuthController(jdbc, auth, null, null);
        assertThrows(ApiException.class, () -> controller.logout(request, Map.of()));
    }
}
