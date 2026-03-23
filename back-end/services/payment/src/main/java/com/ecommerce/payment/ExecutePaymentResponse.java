package com.ecommerce.payment;

public record ExecutePaymentResponse(String paymentId, String state, String message) {}

