package com.zyndex.access;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class AccessControllerTest {

    private JdbcTemplate jdbc;
    private RestTemplate restTemplate;
    private AccessController controller;

    @BeforeEach
    void setUp() {
        jdbc = Mockito.mock(JdbcTemplate.class);
        restTemplate = Mockito.mock(RestTemplate.class);
        controller = new AccessController(jdbc, restTemplate);
    }

    private MockHttpServletRequest roleRequest(String role) {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("X-User-Role", role);
        req.addHeader("X-Internal-Service", "content-service");
        return req;
    }

    @Test
    void checkUserAdminIsAlwaysAuthorized() {
        Map<String, Object> res = controller.check(roleRequest("admin"), 1L, 2L, "READ", "admin", "", "", "FREE");
        assertThat(res.get("authorized")).isEqualTo(true);
    }

    @Test
    void checkThrowsBadRequestWhenUserIdIsNull() {
        assertThatThrownBy(() -> controller.check(roleRequest("user"), null, 2L, "READ", "user", "", "", "FREE"))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", HttpStatus.BAD_REQUEST);
    }

    @Test
    void checkAuthorizedWhenEntitlementExists() {
        when(jdbc.queryForObject(any(String.class), eq(Integer.class), eq(1L), eq(2L), eq("READ")))
                .thenReturn(1);

        Map<String, Object> res = controller.check(roleRequest("user"), 1L, 2L, "READ", "user", "", "", "FREE");
        assertThat(res.get("authorized")).isEqualTo(true);
    }

    @Test
    void checkUnauthorizedWhenNoEntitlementExists() {
        when(jdbc.queryForObject(any(String.class), eq(Integer.class), eq(1L), eq(2L), eq("READ")))
                .thenReturn(0);

        Map<String, Object> res = controller.check(roleRequest("user"), 1L, 2L, "READ", "user", "Physics", "TEXTBOOK", "STUDENT_BASIC");
        assertThat(res.get("authorized")).isEqualTo(true);
        assertThat(res.get("pageLimit")).isEqualTo(7);
        assertThat(res.get("previewOnly")).isEqualTo(true);
    }
    @Test
    void freeReadingQuotaFailsClosedWhenUsageServiceUnavailable() {
        when(restTemplate.getForObject(eq("http://usage-service/api/usage/views/user/1/today"), eq(Map.class)))
                .thenThrow(new org.springframework.web.client.ResourceAccessException("fixture outage"));
        assertThatThrownBy(() -> controller.check(roleRequest("user"), 1L, 2L, "READ", "user", "", "TEXTBOOK", "FREE"))
                .isInstanceOf(ApiException.class)
                .hasFieldOrPropertyWithValue("status", HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void freeReadingQuotaAllowsKnownValidUsage() {
        when(restTemplate.getForObject(eq("http://usage-service/api/usage/views/user/1/today"), eq(Map.class)))
                .thenReturn(Map.of("count", 1, "resourceIds", java.util.List.of(3L)));
        assertThat(controller.check(roleRequest("user"), 1L, 2L, "READ", "user", "", "TEXTBOOK", "FREE").get("authorized")).isEqualTo(true);
    }
}
