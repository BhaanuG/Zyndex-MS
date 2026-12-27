package com.zyndex.gateway;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/** A real loopback gateway and HTTP origin fixture; no production endpoints or credentials. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false", "spring.cloud.service-registry.auto-registration.enabled=false",
        "spring.cloud.discovery.enabled=true", "spring.main.web-application-type=reactive", "server.address=127.0.0.1"
})
class GatewayHttpSecurityTest {
    private static final AtomicInteger FORWARDED = new AtomicInteger();
    private static final AtomicReference<String> LAST_USER = new AtomicReference<>();
    private static final AtomicReference<String> LAST_ROLE = new AtomicReference<>();
    private static final AtomicReference<String> LAST_INTERNAL = new AtomicReference<>();
    private static final String JWT_SECRET = System.getenv("JWT_SECRET");
    private static final String GATEWAY_SECRET = System.getenv("GATEWAY_SECRET");
    private static final String ACTIVE = token("42", "admin");
    private static final String REVOKED = token("43", "user");
    private static final HttpServer ORIGIN = startOrigin();
    @LocalServerPort int gatewayPort;

    private static String token(String id, String role) {
        return Jwts.builder().subject(id).claim("role", role)
                .expiration(Date.from(Instant.now().plusSeconds(900)))
                .signWith(Keys.hmacShaKeyFor(JWT_SECRET.getBytes(StandardCharsets.UTF_8))).compact();
    }

    private static HttpServer startOrigin() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
            server.createContext("/", GatewayHttpSecurityTest::handle);
            server.start();
            return server;
        } catch (IOException ex) { throw new IllegalStateException(ex); }
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String secret = exchange.getRequestHeaders().getFirst("X-Gateway-Secret");
        if (!GATEWAY_SECRET.equals(secret)) { respond(exchange, 403, "{}"); return; }
        if (path.equals("/api/auth/internal/session")) {
            if (!"api-gateway".equals(exchange.getRequestHeaders().getFirst("X-Internal-Service"))) {
                respond(exchange, 403, "{}"); return;
            }
            if (("Bearer " + ACTIVE).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
                respond(exchange, 200, "{\"id\":\"42\",\"role\":\"user\",\"email\":\"fixture@example.test\",\"name\":\"Fixture\"}");
            } else respond(exchange, 401, "{}");
            return;
        }
        LAST_USER.set(exchange.getRequestHeaders().getFirst("X-User-Id"));
        LAST_ROLE.set(exchange.getRequestHeaders().getFirst("X-User-Role"));
        LAST_INTERNAL.set(exchange.getRequestHeaders().getFirst("X-Internal-Service"));
        FORWARDED.incrementAndGet();
        respond(exchange, 200, "{\"fixture\":true}");
    }
    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try(var out = exchange.getResponseBody()) { out.write(bytes); }
    }

    @DynamicPropertySource static void origins(DynamicPropertyRegistry properties) {
        String base = "http://127.0.0.1:" + ORIGIN.getAddress().getPort();
        // Keep the production route IDs, predicates and filter chain; replace only upstream URLs.
        String[] ids = {"content-user-service", "auth-service", "content-service", "access-service", "usage-service", "subscription-service"};
        String[] paths = {
                "Path=/api/users/favorites,/api/users/favorites/**,/api/users/downloads,/api/users/downloads/**,/api/users/recent-views,/api/users/recent-views/**",
                "Path=/api/auth/**,/api/users/**,/api/send-otp,/api/verify-otp,/api/logs/**",
                "Path=/api/resources/**,/api/feedback/**",
                "Path=/api/access/**", "Path=/api/usage/**",
                "Path=/api/subscriptions/**,/api/payments/**,/api/webhooks/**"};
        for (int i = 0; i < ids.length; i++) {
            String prefix = "spring.cloud.gateway.server.webflux.routes[" + i + "].";
            String id = ids[i], predicate = paths[i];
            properties.add(prefix + "id", () -> id);
            properties.add(prefix + "uri", () -> base);
            properties.add(prefix + "predicates[0]", () -> predicate);
        }
        properties.add("spring.cloud.discovery.client.simple.instances.auth-service[0].uri", () -> base);
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + gatewayPort + path))
                .header("X-Gateway-Secret", "client-supplied")
                .header("X-User-Id", "999").header("X-User-Role", "admin")
                .header("X-Internal-Service", "forged-service").GET();
        if (token != null) request.header("Authorization", "Bearer " + token);
        return HttpClient.newHttpClient().send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test void protectedRoutesRejectMissingAndRevokedCredentialsBeforeForwarding() throws Exception {
        int start = FORWARDED.get();
        for (String path : List.of("/api/users/42/profile", "/api/resources/8/file", "/api/access/check",
                "/api/usage/stats/user/42", "/api/subscriptions/me", "/api/users/favorites", "/api/logs")) {
            assertEquals(401, get(path, null).statusCode(), path);
            assertEquals(401, get(path, REVOKED).statusCode(), path);
        }
        assertEquals(start, FORWARDED.get());
    }

    @Test void verifiedPrincipalOverridesForgedHeadersAcrossAllServiceRoutes() throws Exception {
        for (String path : List.of("/api/users/42/profile", "/api/resources/8/file", "/api/access/check",
                "/api/usage/stats/user/42", "/api/subscriptions/me", "/api/users/favorites")) {
            assertEquals(200, get(path, ACTIVE).statusCode(), path);
            assertEquals("42", LAST_USER.get());
            assertEquals("user", LAST_ROLE.get());
            assertNull(LAST_INTERNAL.get());
        }
    }

    @Test void anonymousPublicRouteDoesNotForwardForgedIdentity() throws Exception {
        assertEquals(200, get("/api/resources/featured", null).statusCode());
        assertNull(LAST_USER.get());
        assertNull(LAST_ROLE.get());
        assertNull(LAST_INTERNAL.get());
    }
    @AfterAll static void stopOrigin() { ORIGIN.stop(0); }
}
