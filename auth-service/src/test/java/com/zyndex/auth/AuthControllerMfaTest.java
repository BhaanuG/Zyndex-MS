package com.zyndex.auth;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.client.RestTemplate;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerMfaTest {
    @Test void correctPasswordWithoutSecondFactorDoesNotIssueJwt() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AuthSupport auth = spy(new AuthSupport(jdbc, mock(AppProperties.class), mock(RestTemplate.class)));
        OtpController otp = mock(OtpController.class);
        String email = "reader@example.test";
        Map<String, Object> row = Map.of("id", 123L, "password", auth.passwordEncoder.encode("sample password"));
        Map<String, Object> sanitized = Map.of("id", 123L, "role", "user", "email", email, "terminated", false);
        doReturn(row).when(auth).findUserByEmail(email);
        doReturn(sanitized).when(auth).sanitizeUser(row);
        doReturn(false).when(auth).isMaintenanceMode();
        when(otp.consumeLoginProof(email, "user", "")).thenReturn(false);
        AuthController controller = new AuthController(jdbc, auth, mock(AccountEmailService.class), otp);

        ApiException error = assertThrows(ApiException.class, () ->
                controller.login(new MockHttpServletRequest(), Map.of("email", email, "password", "sample password", "role", "user")));
        assertEquals("OTP_REQUIRED", error.code);
        verify(auth, never()).signToken(anyMap());
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test void passwordPreviewDoesNotIssueJwtOrReturnProfile() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AuthSupport auth = spy(new AuthSupport(jdbc, mock(AppProperties.class), mock(RestTemplate.class)));
        OtpController otp = mock(OtpController.class);
        String email = "reader@example.test";
        Map<String, Object> row = Map.of("id", 123L, "password", auth.passwordEncoder.encode("sample password"));
        doReturn(row).when(auth).findUserByEmail(email);
        doReturn(Map.of("id", 123L, "role", "user", "email", email)).when(auth).sanitizeUser(row);
        doReturn(false).when(auth).isMaintenanceMode();
        AuthController controller = new AuthController(jdbc, auth, mock(AccountEmailService.class), otp);
        Map<String, Object> result = controller.login(new MockHttpServletRequest(),
                Map.of("email", email, "password", "sample password", "role", "user", "preview", true));
        assertFalse(result.containsKey("token"));
        assertFalse(result.containsKey("user"));
        verify(auth, never()).signToken(anyMap());
    }
    @Test void resetRejectsGloballyVerifiedOtpWithoutClientProof() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        AuthSupport auth = spy(new AuthSupport(jdbc, mock(AppProperties.class), mock(RestTemplate.class)));
        OtpController otp = mock(OtpController.class);
        String email = "reader@example.test";
        doReturn(Map.of("id", 123L, "username", "Reader", "role", "STUDENT")).when(auth).findUserByEmail(email);
        AuthController controller = new AuthController(jdbc, auth, mock(AccountEmailService.class), otp);
        ApiException error = assertThrows(ApiException.class, () -> controller.forgotPassword(
                Map.of("email", email, "role", "user", "newPassword", "TestPass123!")));
        assertTrue(error.getMessage().contains("Verify the OTP"));
        verify(otp).consumeVerifiedOtp(email, "user", "PASSWORD_RESET", "");
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }
}
