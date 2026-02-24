package com.example.connectionservice.freekassa;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "freekassa")
public class FreeKassaProperties {

    /**
     * API base url, e.g. https://api.fk.life/v1
     */
    private String baseUrl;

    /**
     * shopId from FreeKassa settings.
     */
    private Long shopId;

    /**
     * API key for HMAC-SHA256 signing.
     */
    private String apiKey;

    /**
     * MERCHANT_ID for SCI notifications.
     */
    private Long merchantId;

    /**
     * Secret word 1 (payment form signature).
     */
    private String secretWord1;

    /**
     * Secret word 2 (notification signature).
     */
    private String secretWord2;

    /**
     * Default notification URL passed to /orders/create.
     */
    private String notificationUrl;

    /**
     * Optional success URL override.
     */
    private String successUrl;

    /**
     * Optional failure URL override.
     */
    private String failureUrl;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Long getShopId() {
        return shopId;
    }

    public void setShopId(Long shopId) {
        this.shopId = shopId;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public Long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(Long merchantId) {
        this.merchantId = merchantId;
    }

    public String getSecretWord1() {
        return secretWord1;
    }

    public void setSecretWord1(String secretWord1) {
        this.secretWord1 = secretWord1;
    }

    public String getSecretWord2() {
        return secretWord2;
    }

    public void setSecretWord2(String secretWord2) {
        this.secretWord2 = secretWord2;
    }

    public String getNotificationUrl() {
        return notificationUrl;
    }

    public void setNotificationUrl(String notificationUrl) {
        this.notificationUrl = notificationUrl;
    }

    public String getSuccessUrl() {
        return successUrl;
    }

    public void setSuccessUrl(String successUrl) {
        this.successUrl = successUrl;
    }

    public String getFailureUrl() {
        return failureUrl;
    }

    public void setFailureUrl(String failureUrl) {
        this.failureUrl = failureUrl;
    }
}

