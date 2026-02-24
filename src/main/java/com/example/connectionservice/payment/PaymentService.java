package com.example.connectionservice.payment;

import com.example.connectionservice.freekassa.FreeKassaClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final FreeKassaClient freeKassaClient;

    public PaymentService(PaymentRepository paymentRepository, FreeKassaClient freeKassaClient) {
        this.paymentRepository = paymentRepository;
        this.freeKassaClient = freeKassaClient;
    }

    @Transactional
    public Payment createPayment(String externalPaymentId,
                                 String telegramId,
                                 String email,
                                 BigDecimal amount,
                                 String currency,
                                 int paymentSystemId,
                                 String ip,
                                 String tel,
                                 String notificationUrl) {

        Payment payment = new Payment();
        payment.setExternalPaymentId(externalPaymentId);
        payment.setTelegramId(telegramId);
        payment.setEmail(email);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        // статус 0 - новый
        payment.setStatus(0);

        payment = paymentRepository.save(payment);

        FreeKassaClient.CreateOrderCommand cmd = new FreeKassaClient.CreateOrderCommand(
                externalPaymentId,
                paymentSystemId,
                email,
                ip,
                amount,
                currency,
                tel,
                notificationUrl
        );
        FreeKassaClient.CreateOrderResult result = freeKassaClient.createOrder(cmd);

        payment.setFkOrderId(result.getOrderId());
        payment.setFkOrderHash(result.getOrderHash());
        payment.setPaymentUrl(result.getLocation());

        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public Payment getByExternalPaymentId(String externalPaymentId) {
        return paymentRepository.findByExternalPaymentId(externalPaymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + externalPaymentId));
    }

    @Transactional
    public void markPaid(String externalPaymentId) {
        Payment payment = getByExternalPaymentId(externalPaymentId);
        payment.setStatus(1);
        paymentRepository.save(payment);
    }
}

