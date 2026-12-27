package com.zyndex.auth;

import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
@ConfigurationPropertiesScan
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    @org.springframework.context.annotation.Bean
    @org.springframework.cloud.client.loadbalancer.LoadBalanced
    public org.springframework.web.client.RestTemplate restTemplate() {
        var factory = new org.springframework.http.client.SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(java.net.HttpURLConnection connection, String method) throws java.io.IOException {
                super.prepareConnection(connection, method);
                connection.setInstanceFollowRedirects(false);
            }
        };
        factory.setConnectTimeout(java.time.Duration.ofSeconds(5));
        factory.setReadTimeout(java.time.Duration.ofSeconds(10));
        var client = new org.springframework.web.client.RestTemplate(factory);
        var internalHosts = java.util.Set.of("auth-service", "access-service", "content-service", "usage-service", "subscription-service");
        client.getInterceptors().add((request, body, execution) -> {
            if (!internalHosts.contains(request.getURI().getHost())) {
                throw new java.io.IOException("Internal client refuses non-service destination.");
            }
            String secret = System.getenv("GATEWAY_SECRET");
            if (secret == null || secret.length() < 32) throw new java.io.IOException("GATEWAY_SECRET must be configured.");
            request.getHeaders().set("X-Gateway-Secret", secret);
            request.getHeaders().set("X-Internal-Service", "auth-service");
            return execution.execute(request, body);
        });
        return client;
    }
}
