package com.example.connectionservice.web;

import com.example.connectionservice.freekassa.FreeKassaProperties;
import com.example.connectionservice.payment.Payment;
import com.example.connectionservice.payment.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@Validated
public class PaymentController {

    private final PaymentService paymentService;
    private final FreeKassaProperties freeKassaProperties;

    public PaymentController(PaymentService paymentService, FreeKassaProperties freeKassaProperties) {
        this.paymentService = paymentService;
        this.freeKassaProperties = freeKassaProperties;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createPayment(@RequestBody CreatePaymentRequest request,
                                                              HttpServletRequest httpRequest) {
        String externalPaymentId = UUID.randomUUID().toString();

        String email = request.getEmail();
        if (email == null || email.isBlank()) {
            // рекомендация FreeKassa: ТГidклиента@telegram.org
            email = request.getTelegramId() + "@telegram.org";
        }

        String clientIp = resolveClientIp(httpRequest);

        Payment payment = paymentService.createPayment(
                externalPaymentId,
                request.getTelegramId(),
                email,
                request.getAmount(),
                request.getCurrency(),
                request.getPaymentSystemId(),
                clientIp,
                request.getTel(),
                freeKassaProperties.getNotificationUrl()
        );

        Map<String, Object> resp = new HashMap<>();
        resp.put("paymentId", payment.getExternalPaymentId());
        resp.put("url", payment.getPaymentUrl());
        resp.put("status", payment.getStatus());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<Map<String, Object>> getPayment(@PathVariable("paymentId") String paymentId) {
        Payment payment = paymentService.getByExternalPaymentId(paymentId);
        Map<String, Object> resp = new HashMap<>();
        resp.put("paymentId", payment.getExternalPaymentId());
        resp.put("status", payment.getStatus());
        resp.put("amount", payment.getAmount());
        resp.put("currency", payment.getCurrency());
        resp.put("url", payment.getPaymentUrl());
        return ResponseEntity.ok(resp);
    }

    private String resolveClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp;
        }
        String remoteAddr = request.getRemoteAddr();
        if ("127.0.0.1".equals(remoteAddr) || "0:0:0:0:0:0:0:1".equals(remoteAddr)) {
            // FreeKassa блокирует 127.0.0.1, поэтому подставляем любой "белый" IP сервера
            return "1.1.1.1";
        }
        return remoteAddr;
    }

    public static class CreatePaymentRequest {

        @NotBlank
        private String telegramId;

        @NotNull
        @Min(1)
        private BigDecimal amount;

        @NotBlank
        private String currency;

        /**
         * Параметр i: способ оплаты (например 44 - СБП, 36 - карта РФ, 43 - SberPay).
         */
        @NotNull
        private Integer paymentSystemId;

        private String email;
        private String tel;

        public String getTelegramId() {
            return telegramId;
        }

        public void setTelegramId(String telegramId) {
            this.telegramId = telegramId;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }

        public Integer getPaymentSystemId() {
            return paymentSystemId;
        }

        public void setPaymentSystemId(Integer paymentSystemId) {
            this.paymentSystemId = paymentSystemId;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getTel() {
            return tel;
        }

        public void setTel(String tel) {
            this.tel = tel;
        }
    }
}

