package com.zyndex.subscription;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentUtrSecurityTest {
    private static final String UTR = "123456789012";
    private static Map<String, Object> row(String status, String utr) {
        Map<String, Object> payment = new HashMap<>();
        payment.put("id", "payment-1");
        payment.put("user_id", 1L);
        payment.put("order_id", "order-1");
        payment.put("plan_id", "STUDENT_BASIC");
        payment.put("previous_plan", "FREE");
        payment.put("amount_paise", 9900L);
        payment.put("status", status);
        payment.put("utr", utr);
        return payment;
    }
    private static PaymentService service(JdbcTemplate jdbc) {
        return new PaymentService(jdbc, mock(RestTemplate.class), mock(JavaMailSender.class));
    }
    @Test void malformedBankReferenceDeniedBeforeDatabase() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        assertEquals(400, assertThrows(ApiException.class, () -> service(jdbc).submitUtrForReview(1L, "payment-1", "invalid")).status.value());
        verifyNoInteractions(jdbc);
    }
    @Test void confirmedPaymentCannotBeResubmittedForReview() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FOR UPDATE"), eq("payment-1"), eq(1L))).thenReturn(List.of(row("SUCCESS", UTR)));
        assertEquals(409, assertThrows(ApiException.class, () -> service(jdbc).submitUtrForReview(1L, "payment-1", UTR)).status.value());
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }
    @Test void repeatedReviewWithSameReferenceIsIdempotent() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FOR UPDATE"), eq("payment-1"), eq(1L))).thenReturn(List.of(row("REVIEW_REQUIRED", UTR)));
        assertEquals("REVIEW_REQUIRED", service(jdbc).submitUtrForReview(1L, "payment-1", UTR).get("status"));
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }
    @Test void referenceClaimedByAnotherPaymentCannotBeReused() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FOR UPDATE"), eq("payment-1"), eq(1L))).thenReturn(List.of(row("PAYMENT_INITIATED", null)));
        when(jdbc.queryForObject(contains("WHERE utr ="), eq(Integer.class), eq(UTR), eq("payment-1"))).thenReturn(0);
        when(jdbc.update(contains("INSERT INTO payment_utr_claims"), eq(UTR), eq("payment-1"))).thenThrow(new DuplicateKeyException("duplicate"));
        when(jdbc.queryForList(contains("FROM payment_utr_claims"), eq(UTR))).thenReturn(List.of(Map.of("payment_id", "other")));
        assertEquals(409, assertThrows(ApiException.class, () -> service(jdbc).submitUtrForReview(1L, "payment-1", UTR)).status.value());
        verify(jdbc, never()).update(contains("UPDATE subscriptions"), any(Object[].class));
    }
    @Test void unverifiedReferenceNeverActivatesSubscription() {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FOR UPDATE"), eq("payment-1"), eq(1L))).thenReturn(List.of(row("PAYMENT_INITIATED", null)));
        when(jdbc.queryForObject(contains("WHERE utr ="), eq(Integer.class), eq(UTR), eq("payment-1"))).thenReturn(0);
        Map<String,Object> result = service(jdbc).submitUtrForReview(1L, "payment-1", UTR);
        assertEquals("REVIEW_REQUIRED", result.get("status"));
        assertFalse(result.containsKey("gracePeriodEndsAt"));
        verify(jdbc, never()).update(contains("INSERT INTO subscriptions"), any(Object[].class));
        verify(jdbc, never()).update(contains("UPDATE subscriptions"), any(Object[].class));
    }
}
