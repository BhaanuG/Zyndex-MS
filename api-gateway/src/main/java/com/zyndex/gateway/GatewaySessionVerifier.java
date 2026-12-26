package com.zyndex.gateway;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.time.Duration;

@Component
public class GatewaySessionVerifier {
    private final WebClient client;

    public GatewaySessionVerifier(@Qualifier("internalSessionWebClient") WebClient.Builder builder) {
        client = builder.build();
    }

    public record Principal(String id, String role, String email, String name) {}
    public record Verification(HttpStatus status, Principal principal) {}

    public Mono<Verification> verify(String token, String secret) {
        return client.get().uri("http://auth-service/api/auth/internal/session")
                .headers(headers -> {
                    headers.setBearerAuth(token);
                    headers.set("X-Gateway-Secret", secret);
                    headers.set("X-Internal-Service", "api-gateway");
                })
                .exchangeToMono(response -> {
                    if (response.statusCode().is2xxSuccessful()) {
                        return response.bodyToMono(Principal.class)
                                .map(principal -> new Verification(HttpStatus.OK, principal))
                                .defaultIfEmpty(new Verification(HttpStatus.SERVICE_UNAVAILABLE, null));
                    }
                    HttpStatus status = response.statusCode().value() == 401 ? HttpStatus.UNAUTHORIZED
                            : response.statusCode().value() == 403 ? HttpStatus.FORBIDDEN : HttpStatus.SERVICE_UNAVAILABLE;
                    return response.releaseBody().thenReturn(new Verification(status, null));
                })
                .timeout(Duration.ofSeconds(5))
                .onErrorReturn(new Verification(HttpStatus.SERVICE_UNAVAILABLE, null));
    }
}
