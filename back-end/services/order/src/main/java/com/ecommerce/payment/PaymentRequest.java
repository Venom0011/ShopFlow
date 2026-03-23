package com.ecommerce.payment;

import com.ecommerce.customer.CustomerResponse;
import com.ecommerce.order.PaymentMethod;

import java.math.BigDecimal;

public record PaymentRequest(

        BigDecimal amount,
        String currency,
        PaymentMethod paymentMethod,
        Integer orderId,
        String orderReference,
        CustomerResponse customer,
        String intent,
        String description
) {
}
