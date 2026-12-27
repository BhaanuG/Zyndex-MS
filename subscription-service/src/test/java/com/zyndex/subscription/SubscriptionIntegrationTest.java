package com.zyndex.subscription;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = SubscriptionServiceApplication.class, properties = "WEBHOOK_SECRET=fixture-only-webhook-key-not-for-production")
@AutoConfigureMockMvc
public class SubscriptionIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @SuppressWarnings("removal")
    @MockitoBean
    private JavaMailSender mailSender;

    private static final String GATEWAY_SECRET = System.getenv("GATEWAY_SECRET");

    @BeforeEach
    public void setup() {
        jdbc.execute("DELETE FROM payment_webhook_deliveries");
        jdbc.execute("DELETE FROM payment_utr_claims");
        jdbc.execute("DELETE FROM payments");
        jdbc.execute("DELETE FROM subscriptions");
    }

    @Test
    public void testCheckoutAuthentication() throws Exception {
        // Unauthenticated user cannot create checkout
        mockMvc.perform(post("/api/subscriptions/checkout")
                .header("X-Gateway-Secret", GATEWAY_SECRET)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"planId\":\"STUDENT_PLUS\"}"))
                .andExpect(status().isUnauthorized());

        // Authenticated user can create checkout
        mockMvc.perform(post("/api/subscriptions/checkout")
                .header("X-User-Id", "123")
                .header("X-Gateway-Secret", GATEWAY_SECRET)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"planId\":\"STUDENT_PLUS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentId").exists())
                .andExpect(jsonPath("$.qrUrl").exists())
                .andExpect(jsonPath("$.amount").value(19900)); // Uses backend plan price (₹199 = 19900 paise)
    }

    @Test
    public void testPaymentStatus() throws Exception {
        String paymentId = "PAY_TEST_STATUS";
        java.sql.Timestamp futureTime = java.sql.Timestamp.from(java.time.Instant.now().plusSeconds(3600));
        jdbc.update("INSERT INTO payments (id, user_id, gateway, gateway_payment_id, gateway_order_id, gateway_qr_id, amount_paise, payment_method, status, expires_at, plan_id) " +
                "VALUES (?, 123, 'SIMULATED', 'PAY_TEST_STATUS', 'ORD_TEST_STATUS', 'qr_status', 19900, 'UPI', 'PENDING', ?, 'STUDENT_PLUS')",
                paymentId, futureTime);

        // Payment status endpoint returns correct state
        mockMvc.perform(get("/api/subscriptions/payment-status/" + paymentId)
                .header("X-User-Id", "123")
                .header("X-Gateway-Secret", GATEWAY_SECRET))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
        mockMvc.perform(get("/api/subscriptions/payment-status/" + paymentId)
                .header("X-User-Id", "456")
                .header("X-Gateway-Secret", GATEWAY_SECRET))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testUnsignedWebhookCannotActivatePayment() throws Exception {
        var future = java.sql.Timestamp.from(java.time.Instant.now().plusSeconds(3600));
        jdbc.update("INSERT INTO payments (id, order_id, user_id, gateway, gateway_payment_id, gateway_order_id, amount_paise, currency, payment_method, status, expires_at, plan_id) "
                        + "VALUES ('PAY_FIXTURE', 'ORDER_FIXTURE', 123, 'UPI_DIRECT', 'PAY_FIXTURE', 'ORDER_FIXTURE', 19900, 'INR', 'UPI', 'PAYMENT_INITIATED', ?, 'STUDENT_PLUS')", future);
        String payload = "{\"event\":\"SUCCESS\",\"orderId\":\"ORDER_FIXTURE\",\"amountPaise\":19900,\"currency\":\"INR\"}";
        for (String callback : java.util.List.of("/api/subscriptions/webhook", "/api/webhooks", "/api/payments/webhook")) {
            mockMvc.perform(post(callback)
                    .header("X-Gateway-Secret", GATEWAY_SECRET)
                    .contentType(MediaType.APPLICATION_JSON).content(payload))
                    .andExpect(status().isUnauthorized());
        }
        org.junit.jupiter.api.Assertions.assertEquals("PAYMENT_INITIATED", jdbc.queryForObject(
                "SELECT status FROM payments WHERE id = 'PAY_FIXTURE'", String.class));
        org.junit.jupiter.api.Assertions.assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM subscriptions", Integer.class));
    }
}
