package com.zyndex.access;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InternalAccessTest {
    @Test void browserCannotRequestEntitlementDecisionDirectly() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AccessController controller = new AccessController(jdbc, mock(RestTemplate.class));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "123");
        request.addHeader("X-User-Role", "user");
        assertThrows(ApiException.class, () -> controller.check(request, 456L, 1L, "READ", "admin", "", "", "FREE"));
        verifyNoInteractions(jdbc);
    }
    @Test void accessCheckNoLongerExemptsTheServiceCredential() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/access/check");
        request.addHeader("X-Internal-Service", "content-service");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        new GatewaySecretFilter().doFilter(request, response, chain);
        assertEquals(403, response.getStatus());
        verifyNoInteractions(chain);
    }
}
