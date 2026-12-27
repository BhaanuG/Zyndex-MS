package com.zyndex.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class JwtValidationFilter implements GlobalFilter, Ordered {

    private final String jwtSecret;
    private final GatewaySessionVerifier verifier;

    public JwtValidationFilter(@Value("${zyndex.jwt-secret}") String jwtSecret,
                               GatewaySessionVerifier verifier) {
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) throw new IllegalArgumentException("JWT_SECRET must be at least 32 bytes.");
        this.jwtSecret = jwtSecret;
        this.verifier = verifier;
    }

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/check-login",
            "/api/auth/register",
            "/api/auth/admin-request",
            "/api/auth/account-details",
            "/api/auth/verify-code",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            "/api/send-otp",
            "/api/verify-otp",
            "/api/users/maintenance-mode",
            "/api/users/maintenance-officially-active",
            "/api/auth/check-status",
            "/api/auth/check-trusted-device",
            "/api/health",
            "/api/feedback/contact",
            "/api/resources/categories",
            "/api/resources/featured",
            "/api/resources/storage",
            "/api/resources/search",
            "/api/subscriptions/plans",
            "/api/subscriptions/webhook",
            "/api/webhooks",
            "/api/payments/webhook"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        String gatewaySecret = System.getenv("GATEWAY_SECRET");
        if (gatewaySecret == null || gatewaySecret.length() < 32) {
            return onError(exchange, "Gateway configuration unavailable", "GATEWAY_CONFIG", HttpStatus.SERVICE_UNAVAILABLE);
        }

        // Strip client-supplied security headers to prevent HTTP header spoofing and inject Gateway Secret
        ServerHttpRequest.Builder requestBuilder = request.mutate();
        requestBuilder.headers(headers -> {
            headers.remove("X-Gateway-Secret");
            headers.remove("X-Internal-Service");
            headers.remove("X-Internal-Secret");
            headers.remove("X-User-Id");
            headers.remove("X-User-Role");
            headers.remove("X-User-Email");
            headers.remove("X-User-Name");
            headers.remove("X-Forwarded-For");
            headers.remove("X-Real-IP");
            headers.remove("X-Client-IP");
        });
        requestBuilder.header("X-Gateway-Secret", gatewaySecret);

        // Resolve client real IP from gateway remote address
        String clientIp = null;
        if (request.getRemoteAddress() != null && request.getRemoteAddress().getAddress() != null) {
            clientIp = request.getRemoteAddress().getAddress().getHostAddress();
            // Normalize IPv6 loopback
            if ("0:0:0:0:0:0:0:1".equals(clientIp) || "::1".equals(clientIp)) {
                clientIp = "127.0.0.1";
            }
        }
        if (clientIp != null && !clientIp.isBlank()) {
            requestBuilder.header("X-Forwarded-For", clientIp);
            requestBuilder.header("X-Real-IP", clientIp);
        }

        request = requestBuilder.build();
        exchange = exchange.mutate().request(request).build();

        // Check if path is public
        boolean isPublic = isPublicPath(path);

        String token = extractToken(request);

        if (token == null) {
            if (isPublic) {
                return chain.filter(exchange);
            }
            return onError(exchange, "Authorization token is missing", "TOKEN_MISSING", HttpStatus.UNAUTHORIZED);
        }

        try {
            if (!JwtTokenShape.isSignedCompact(token)) throw new IllegalArgumentException("Unsupported token format.");
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey())
                    .zip().clear().and()
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // Check current account state and JWT version at the authority before granting access to any service.
            final ServerWebExchange checkedExchange = exchange;
            final ServerHttpRequest checkedRequest = request;
            return verifier.verify(token, gatewaySecret).flatMap(result -> {
                GatewaySessionVerifier.Principal principal = result.principal();
                if (result.status() == HttpStatus.OK && principal != null
                        && claims.getSubject().equals(principal.id())
                        && ("admin".equals(principal.role()) || "user".equals(principal.role()))) {
                    ServerHttpRequest authenticated = checkedRequest.mutate()
                            .header("X-User-Id", principal.id())
                            .header("X-User-Role", principal.role())
                            .header("X-User-Email", principal.email())
                            .header("X-User-Name", principal.name())
                            .build();
                    return chain.filter(checkedExchange.mutate().request(authenticated).build());
                }
                if (isPublic) return chain.filter(checkedExchange.mutate().request(
                        checkedRequest.mutate().headers(headers -> headers.remove(HttpHeaders.AUTHORIZATION)).build()).build());
                HttpStatus status = result.status() == HttpStatus.OK ? HttpStatus.UNAUTHORIZED : result.status();
                String code = status == HttpStatus.SERVICE_UNAVAILABLE ? "AUTH_UNAVAILABLE" : "SESSION_REVOKED";
                return onError(checkedExchange, "Session cannot be verified. Please try again or sign in.", code, status);
            });

        } catch (ExpiredJwtException eje) {
            if (isPublic) {
                return chain.filter(exchange.mutate().request(request.mutate().headers(headers -> headers.remove(HttpHeaders.AUTHORIZATION)).build()).build());
            }
            return onError(exchange, "Your session has expired due to 2 hours and 30 minutes window limit. Please log in again to continue.", "SESSION_EXPIRED", HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            if (isPublic) {
                return chain.filter(exchange.mutate().request(request.mutate().headers(headers -> headers.remove(HttpHeaders.AUTHORIZATION)).build()).build());
            }
            return onError(exchange, "Invalid or expired authorization token", "INVALID_TOKEN", HttpStatus.UNAUTHORIZED);
        }
    }

    private boolean isPublicPath(String path) {
        if (path.equals("/api/resources") || path.equals("/api/resources/")) {
            return true;
        }
        for (String prefix : PUBLIC_PATHS) {
            if (path.equals(prefix) || path.equals(prefix + "/")) {
                return true;
            }
        }
        // Category paths /api/resources/category/... and ratings paths /api/resources/.../ratings are public
        if (path.startsWith("/api/resources/category/")) {
            return true;
        }
        if (path.matches("^/api/resources/\\d+/ratings$")) {
            return true;
        }
        return false;
    }

    private String extractToken(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private SecretKey secretKey() {
        byte[] seed = jwtSecret.getBytes(StandardCharsets.UTF_8);
        byte[] key = new byte[Math.max(32, seed.length)];
        System.arraycopy(seed, 0, key, 0, seed.length);
        return Keys.hmacShaKeyFor(key);
    }

    private Mono<Void> onError(ServerWebExchange exchange, String err, String code, HttpStatus status) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
        String path = exchange.getRequest().getURI().getPath();
        String timestamp = java.time.Instant.now().toString();
        String body = String.format(
            "{\"timestamp\":\"%s\",\"status\":%d,\"error\":\"%s\",\"code\":\"%s\",\"message\":\"%s\",\"path\":\"%s\"}",
            timestamp, status.value(), status.getReasonPhrase(), code, err, path
        );
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8))));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
