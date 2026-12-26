package com.zyndex.content;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.http.MediaType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class InternalTransportTest {
    @Test void trustedServiceIdentityIsAttachedToInternalRequest() {
        RestTemplate client = new ContentServiceApplication().restTemplate();
        var server = MockRestServiceServer.bindTo(client).build();
        String secret = System.getenv().getOrDefault("GATEWAY_SECRET", "zyndex-gateway-secret-123");
        server.expect(requestTo("http://access-service/api/access/check"))
                .andExpect(header("X-Gateway-Secret", secret))
                .andExpect(header("X-Internal-Service", "content-service"))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        client.getForObject("http://access-service/api/access/check", String.class);
        server.verify();
    }
}
