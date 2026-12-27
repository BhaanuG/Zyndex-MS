package com.zyndex.auth;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestTemplate;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GatewaySessionTest {
    private static final String KEY = "test-only-jwt-signing-key-32-bytes-or-more";
    @Test void oldSessionVersionFailsCurrentAccountValidation() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AppProperties props = mock(AppProperties.class);
        when(props.jwtSecret()).thenReturn(KEY);
        AuthSupport auth = spy(new AuthSupport(jdbc, props, mock(RestTemplate.class)));
        Map<String, Object> row = Map.of("id", 123L, "active", true, "is_terminated", false, "session_token_version", 2, "email", "reader@example.test");
        doReturn(row).when(auth).findUserById(123L);
        doReturn(Map.of("id", 123L, "role", "user", "email", "reader@example.test")).when(auth).sanitizeUser(row);
        doReturn(false).when(auth).isMaintenanceMode();
        String token = Jwts.builder().subject("123").claim("v", 1)
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(KEY.getBytes(StandardCharsets.UTF_8))).compact();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        assertEquals(401, assertThrows(ApiException.class, () -> auth.requireUser(request)).status.value());
    }

    @Test void terminatedAccountCannotUseEvenCurrentVersionToken() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AppProperties props = mock(AppProperties.class);
        when(props.jwtSecret()).thenReturn(KEY);
        AuthSupport auth = spy(new AuthSupport(jdbc, props, mock(RestTemplate.class)));
        var row = Map.<String,Object>of("id", 123L, "active", true, "is_terminated", true, "session_token_version", 2, "email", "reader@example.test");
        doReturn(row).when(auth).findUserById(123L);
        String token = Jwts.builder().subject("123").claim("v", 2)
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(KEY.getBytes(StandardCharsets.UTF_8))).compact();
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        assertEquals(403, assertThrows(ApiException.class, () -> auth.requireUser(request)).status.value());
    }

    @Test void sessionIntrospectionRejectsExternalCaller() {
        AuthSupport auth = mock(AuthSupport.class);
        AuthController controller = new AuthController(mock(JdbcTemplate.class), auth, mock(AccountEmailService.class), mock(OtpController.class));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer example");
        assertEquals(403, assertThrows(ApiException.class, () -> controller.validateGatewaySession(request)).status.value());
        verifyNoInteractions(auth);
    }
}
