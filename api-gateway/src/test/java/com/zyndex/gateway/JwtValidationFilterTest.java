package com.zyndex.gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtValidationFilterTest {
    private static final String KEY = "test-only-jwt-signing-key-32-bytes-or-more";
    private static String jwt() {
        return Jwts.builder().subject("123").claim("role", "admin").claim("v", 1)
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(Keys.hmacShaKeyFor(KEY.getBytes(StandardCharsets.UTF_8))).compact();
    }

    @Test void rejectsWeakSigningKey() {
        assertThrows(IllegalArgumentException.class, () -> new JwtValidationFilter("short", mock(GatewaySessionVerifier.class)));
    }

    @Test void revokedJwtNeverReachesProtectedService() {
        GatewaySessionVerifier verifier = mock(GatewaySessionVerifier.class);
        when(verifier.verify(anyString(), anyString())).thenReturn(Mono.just(
                new GatewaySessionVerifier.Verification(HttpStatus.UNAUTHORIZED, null)));
        JwtValidationFilter filter = new JwtValidationFilter(KEY, verifier);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/usage/stats/user/123")
                .header("Authorization", "Bearer " + jwt()));
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        filter.filter(exchange, chain).block();
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verifyNoInteractions(chain);
    }

    @Test void currentRoleFromAuthServiceOverridesTokenAndForgedHeaders() {
        GatewaySessionVerifier verifier = mock(GatewaySessionVerifier.class);
        when(verifier.verify(anyString(), anyString())).thenReturn(Mono.just(
                new GatewaySessionVerifier.Verification(HttpStatus.OK,
                        new GatewaySessionVerifier.Principal("123", "user", "reader@example.test", "Reader"))));
        JwtValidationFilter filter = new JwtValidationFilter(KEY, verifier);
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/subscriptions/me")
                .header("Authorization", "Bearer " + jwt()).header("X-User-Role", "admin"));
        AtomicReference<String> role = new AtomicReference<>();
        filter.filter(exchange, next -> {
            role.set(next.getRequest().getHeaders().getFirst("X-User-Role"));
            return Mono.empty();
        }).block();
        assertEquals("user", role.get());
    }

    @Test void queryCredentialsAreNotAcceptedForPdfRoute() {
        GatewaySessionVerifier verifier = mock(GatewaySessionVerifier.class);
        JwtValidationFilter filter = new JwtValidationFilter(KEY, verifier);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/resources/8/file?token=" + jwt()));
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        filter.filter(exchange, chain).block();
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        verifyNoInteractions(verifier, chain);
    }
}
