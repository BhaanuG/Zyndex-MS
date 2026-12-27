package com.zyndex.subscription;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentWebhookSecurityTest {
    private static final String KEY = "test-only-provider-webhook-key-32-bytes";
    private static PaymentService service(JdbcTemplate jdbc, String secret) {
        PaymentService service = new PaymentService(jdbc, mock(RestTemplate.class), mock(JavaMailSender.class));
        ReflectionTestUtils.setField(service, "webhookSecret", secret);
        return service;
    }
    private static byte[] bytes(String data) { return data.getBytes(StandardCharsets.UTF_8); }
    private static String sign(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(bytes(KEY), "HmacSHA256"));
        return java.util.HexFormat.of().formatHex(mac.doFinal(bytes(data)));
    }
    @Test void unconfiguredWebhookFailsClosedBeforeDatabase() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        PaymentService service = service(jdbc, "");
        assertEquals(503, assertThrows(ApiException.class,
                () -> service.processWebhook(bytes("{}"), null, null, null, null, null)).status.value());
        verifyNoInteractions(jdbc);
    }
    @Test void missingOrInvalidSignatureCannotReachDatabase() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        PaymentService service = service(jdbc, KEY);
        assertEquals(401, assertThrows(ApiException.class,
                () -> service.processWebhook(bytes("{}"), null, null, null, null, null)).status.value());
        verifyNoInteractions(jdbc);
    }
    @Test void signedMockAndUnsignedEventHeaderCannotAuthorizePayment() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        PaymentService service = service(jdbc, KEY);
        String mock = "{\"event\":{\"status\":\"SUCCESS\"}}";
        assertEquals(400, assertThrows(ApiException.class,
                () -> service.processWebhook(bytes(mock), sign(mock), null, null, null, null)).status.value());
        String missing = "{}";
        assertEquals(400, assertThrows(ApiException.class,
                () -> service.processWebhook(bytes(missing), sign(missing), null, null, null, "SUCCESS")).status.value());
        verifyNoInteractions(jdbc);
    }
    @Test void signedSuccessRequiresExactAmountAndCurrency() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        PaymentService service = service(jdbc, KEY);
        String payload = "{\"event\":\"SUCCESS\",\"orderId\":\"order-1\",\"amountPaise\":99.5,\"currency\":\"INR\"}";
        assertEquals(400, assertThrows(ApiException.class,
                () -> service.processWebhook(bytes(payload), sign(payload), null, null, null, null)).status.value());
        String missing = "{\"event\":\"SUCCESS\",\"orderId\":\"order-1\"}";
        assertEquals(400, assertThrows(ApiException.class,
                () -> service.processWebhook(bytes(missing), sign(missing), null, null, null, null)).status.value());
        verifyNoInteractions(jdbc);
    }
    @Test void confirmedPaymentCannotBeDowngradedByLaterEvent() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        PaymentService service = service(jdbc, KEY);
        when(jdbc.queryForObject(anyString(), eq(Integer.class), anyString())).thenReturn(0);
        Map<String,Object> payment = Map.of("id","payment-1","order_id","order-1","user_id",1L,"amount_paise",9900L,
                "currency","INR","plan_id","STUDENT_BASIC","status","SUCCESS");
        when(jdbc.queryForList(contains("FOR UPDATE"), eq("order-1"), eq("order-1"), eq("order-1"))).thenReturn(List.of(payment));
        String event = "{\"event\":\"FAILED\",\"orderId\":\"order-1\"}";
        Map<String,Object> result = service.processWebhook(bytes(event), sign(event), null, null, null, null);
        assertEquals("SUCCESS", result.get("status"));
        verify(jdbc, never()).update(startsWith("UPDATE payments"), any(Object[].class));
    }
}
