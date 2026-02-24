package com.example.connectionservice.freekassa;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

@Component
public class FreeKassaClient {

    private final RestTemplate restTemplate;
    private final FreeKassaProperties properties;

    public FreeKassaClient(FreeKassaProperties properties) {
        this.properties = properties;
        this.restTemplate = new RestTemplate();
    }

    public CreateOrderResult createOrder(CreateOrderCommand command) {
        long nonce = Instant.now().getEpochSecond();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("shopId", properties.getShopId());
        payload.put("nonce", nonce);
        payload.put("paymentId", command.getPaymentId());
        payload.put("i", command.getPaymentSystemId());
        payload.put("email", command.getEmail());
        payload.put("ip", command.getIp());
        payload.put("amount", command.getAmount());
        payload.put("currency", command.getCurrency());

        if (command.getTel() != null) {
            payload.put("tel", command.getTel());
        }

        String notificationUrl = command.getNotificationUrl() != null
                ? command.getNotificationUrl()
                : properties.getNotificationUrl();
        if (notificationUrl != null) {
            payload.put("notification_url", notificationUrl);
        }

        if (properties.getSuccessUrl() != null) {
            payload.put("success_url", properties.getSuccessUrl());
        }
        if (properties.getFailureUrl() != null) {
            payload.put("failure_url", properties.getFailureUrl());
        }

        String signature = sign(payload);
        payload.put("signature", signature);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        String url = properties.getBaseUrl() + "/orders/create";

        CreateOrderResponse response = restTemplate.postForObject(url, entity, CreateOrderResponse.class);
        if (response == null) {
            throw new IllegalStateException("Empty response from FreeKassa");
        }
        if (!"success".equalsIgnoreCase(response.getType())) {
            throw new IllegalStateException("FreeKassa error: " + response.getType());
        }

        return new CreateOrderResult(response.getOrderId(), response.getOrderHash(), response.getLocation());
    }

    private String sign(Map<String, Object> data) {
        // sort keys alphabetically and join values with '|'
        Map<String, Object> sorted = new TreeMap<>(data);
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Object value : sorted.values()) {
            if (!first) {
                sb.append('|');
            }
            sb.append(String.valueOf(value));
            first = false;
        }
        String message = sb.toString();
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(properties.getApiKey().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] rawHmac = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(rawHmac.length * 2);
            for (byte b : rawHmac) {
                String h = Integer.toHexString(b & 0xff);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Error while signing FreeKassa request", e);
        }
    }

    public static class CreateOrderCommand {
        private final String paymentId;
        private final int paymentSystemId;
        private final String email;
        private final String ip;
        private final BigDecimal amount;
        private final String currency;
        private final String tel;
        private final String notificationUrl;

        public CreateOrderCommand(String paymentId,
                                  int paymentSystemId,
                                  String email,
                                  String ip,
                                  BigDecimal amount,
                                  String currency,
                                  String tel,
                                  String notificationUrl) {
            this.paymentId = paymentId;
            this.paymentSystemId = paymentSystemId;
            this.email = email;
            this.ip = ip;
            this.amount = amount;
            this.currency = currency;
            this.tel = tel;
            this.notificationUrl = notificationUrl;
        }

        public String getPaymentId() {
            return paymentId;
        }

        public int getPaymentSystemId() {
            return paymentSystemId;
        }

        public String getEmail() {
            return email;
        }

        public String getIp() {
            return ip;
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public String getCurrency() {
            return currency;
        }

        public String getTel() {
            return tel;
        }

        public String getNotificationUrl() {
            return notificationUrl;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class CreateOrderResponse {

        private String type;

        @JsonProperty("orderId")
        private Long orderId;

        @JsonProperty("orderHash")
        private String orderHash;

        @JsonProperty("location")
        private String location;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }

        public String getOrderHash() {
            return orderHash;
        }

        public void setOrderHash(String orderHash) {
            this.orderHash = orderHash;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }
    }

    public static class CreateOrderResult {
        private final Long orderId;
        private final String orderHash;
        private final String location;

        public CreateOrderResult(Long orderId, String orderHash, String location) {
            this.orderId = orderId;
            this.orderHash = orderHash;
            this.location = location;
        }

        public Long getOrderId() {
            return orderId;
        }

        public String getOrderHash() {
            return orderHash;
        }

        public String getLocation() {
            return location;
        }
    }
}

