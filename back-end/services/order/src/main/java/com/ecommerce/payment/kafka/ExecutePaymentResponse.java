package com.ecommerce.payment.kafka;

public record ExecutePaymentResponse(String paymentId, String state, String message) {}

