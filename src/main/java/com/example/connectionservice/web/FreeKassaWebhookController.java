package com.example.connectionservice.web;

import com.example.connectionservice.freekassa.FreeKassaProperties;
import com.example.connectionservice.payment.PaymentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/freekassa")
public class FreeKassaWebhookController {

    private static final List<String> ALLOWED_IPS = Arrays.asList(
            "168.119.157.136",
            "168.119.60.227",
            "178.154.197.79",
            "51.250.54.238"
    );

    private final FreeKassaProperties properties;
    private final PaymentService paymentService;

    public FreeKassaWebhookController(FreeKassaProperties properties, PaymentService paymentService) {
        this.properties = properties;
        this.paymentService = paymentService;
    }

    @PostMapping(value = "/notify", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> handleNotification(
            HttpServletRequest request,
            @RequestParam("MERCHANT_ID") Long merchantId,
            @RequestParam("AMOUNT") String amount,
            @RequestParam("MERCHANT_ORDER_ID") String merchantOrderId,
            @RequestParam("SIGN") String sign,
            @RequestHeader(value = "X-Real-IP", required = false) String realIpHeader
    ) {
        String ip = resolveSenderIp(request, realIpHeader);
        if (!ALLOWED_IPS.contains(ip)) {
            return ResponseEntity.badRequest().body("hacking attempt!");
        }

        if (!merchantId.equals(properties.getMerchantId())) {
            return ResponseEntity.badRequest().body("wrong merchant");
        }

        String expected = md5(merchantId + ":" + amount + ":" + properties.getSecretWord2() + ":" + merchantOrderId);
        if (!expected.equalsIgnoreCase(sign)) {
            return ResponseEntity.badRequest().body("wrong sign");
        }

        // здесь можно дополнительно проверить сумму и текущее состояние заявки
        paymentService.markPaid(merchantOrderId);

        return ResponseEntity.ok("YES");
    }

    private String resolveSenderIp(HttpServletRequest request, String realIpHeader) {
        if (realIpHeader != null && !realIpHeader.isBlank()) {
            return realIpHeader;
        }
        return request.getRemoteAddr();
    }

    private String md5(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                String h = Integer.toHexString(b & 0xff);
                if (h.length() == 1) {
                    sb.append('0');
                }
                sb.append(h);
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("MD5 error", e);
        }
    }
}

