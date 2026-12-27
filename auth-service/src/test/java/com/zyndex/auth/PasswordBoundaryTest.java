package com.zyndex.auth;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordBoundaryTest {
    @Test void profileCannotChangePasswordWithoutVerifiedFlow() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AuthSupport auth = mock(AuthSupport.class);
        var request = new MockHttpServletRequest();
        when(auth.requireUser(request)).thenReturn(Map.of("id", 1L, "email", "user@example.test"));
        var controller = new UserController(jdbc, auth, null, null, null);
        assertThrows(ApiException.class, () -> controller.updateProfile(request, Map.of("name", "Reader", "password", "TestPass123!")));
        verifyNoInteractions(jdbc);
    }
    @Test void bcryptRejectsOverlongUtf8Inputs() {
        var encoder = new StrictBcryptPasswordEncoder();
        String valid = "a".repeat(72);
        String hash = encoder.encode(valid);
        assertTrue(encoder.matches(valid, hash));
        assertFalse(encoder.matches(valid + "extra", hash));
        assertThrows(IllegalArgumentException.class, () -> encoder.encode("é".repeat(37)));
    }
}
