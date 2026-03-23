package com.ecommerce.payment;

import java.util.concurrent.CompletableFuture;

public record CreatedPaymentResponse(String paymentId, String approvalUrl) {}
