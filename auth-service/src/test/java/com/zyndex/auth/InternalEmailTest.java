package com.zyndex.auth;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InternalEmailTest {
    @Test void browserCannotTriggerInternalSubscriptionEmail() {
        AccountEmailService mail = mock(AccountEmailService.class);
        AuthSupport auth = mock(AuthSupport.class);
        UserController controller = new UserController(mock(JdbcTemplate.class), auth, mock(SqlSupport.class), mail, mock(OtpController.class));
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Id", "123");
        assertEquals(403, assertThrows(ApiException.class,
                () -> controller.sendSubscriptionEmail(request, Map.of("userId", 456))).status.value());
        verifyNoInteractions(auth, mail);
    }
}
