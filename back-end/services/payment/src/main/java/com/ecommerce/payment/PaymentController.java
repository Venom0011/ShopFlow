package com.ecommerce.payment;

import com.paypal.api.payments.Payment;
import com.paypal.base.rest.PayPalRESTException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<CreatedPaymentResponse> createPayment(@RequestBody @Valid
                                                 PaymentRequest request) throws PayPalRESTException {
        log.info("Payment Request,{}",request);
        CreatedPaymentResponse createdPaymentResponse = paymentService.createPayment(request);
        log.info("Payment response,{}",createdPaymentResponse);
        return ResponseEntity.ok(createdPaymentResponse);
    }

    @GetMapping("/execute")
    public ResponseEntity<ExecutePaymentResponse> executePayment(
            @RequestParam("paymentId") String paymentId,
            @RequestParam("PayerID") String payerId
    ) {
        try {
            return ResponseEntity.ok(paymentService.executePayment(paymentId, payerId));
        } catch (PayPalRESTException e) {
            return ResponseEntity.status(502)
                    .body(new ExecutePaymentResponse(paymentId, "failed", e.getMessage()));
        }
    }

    @GetMapping("/success")
    public ExecutePaymentResponse paymentSuccess(
            @RequestParam("paymentId") String paymentId,
            @RequestParam("PayerID") String payerId
    ) {
        try {
            return paymentService.executePayment(paymentId,payerId);
        } catch (PayPalRESTException e) {
            System.out.print("Error occurred:: "+e);
        }
        return null;
    }

    @GetMapping("/payment/cancel")
    public ResponseEntity<String> paymentCancel() {
        return ResponseEntity.ok("Payment failed");
    }
}
