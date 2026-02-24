package com.example.connectionservice.payment;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Идентификатор заказа в Вашем магазине (paymentId, который передаем в FreeKassa).
     */
    @Column(name = "external_payment_id", unique = true, nullable = false)
    private String externalPaymentId;

    /**
     * ID заказа FreeKassa (orderId).
     */
    @Column(name = "fk_order_id")
    private Long fkOrderId;

    @Column(name = "fk_order_hash")
    private String fkOrderHash;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(length = 10, nullable = false)
    private String currency;

    /**
     * Статус по схеме FreeKassa (0,1,6,8,9).
     */
    @Column(nullable = false)
    private Integer status;

    /**
     * Telegram ID клиента.
     */
    @Column(name = "telegram_id")
    private String telegramId;

    private String email;

    @Column(name = "payment_url", length = 1024)
    private String paymentUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getExternalPaymentId() {
        return externalPaymentId;
    }

    public void setExternalPaymentId(String externalPaymentId) {
        this.externalPaymentId = externalPaymentId;
    }

    public Long getFkOrderId() {
        return fkOrderId;
    }

    public void setFkOrderId(Long fkOrderId) {
        this.fkOrderId = fkOrderId;
    }

    public String getFkOrderHash() {
        return fkOrderHash;
    }

    public void setFkOrderHash(String fkOrderHash) {
        this.fkOrderHash = fkOrderHash;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getTelegramId() {
        return telegramId;
    }

    public void setTelegramId(String telegramId) {
        this.telegramId = telegramId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPaymentUrl() {
        return paymentUrl;
    }

    public void setPaymentUrl(String paymentUrl) {
        this.paymentUrl = paymentUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}

