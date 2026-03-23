package com.ecommerce.payment;
import java.math.BigDecimal;

public record PaymentRequest(
        BigDecimal amount,
        String currency,
        PaymentMethod paymentMethod,
        Integer orderId,
        String orderReference,
        Customer customer,
        String intent,
        String description
) {
}
