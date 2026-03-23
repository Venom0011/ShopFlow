package com.ecommerce.payment;

import com.ecommerce.notification.NotificationProducer;
import com.ecommerce.notification.PaymentNotificationRequest;
import com.ecommerce.payment.payment_confirmation.PaymentConfirmationProducer;
import com.paypal.api.payments.*;
import com.paypal.api.payments.Payment;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository paymentRepository;
    private final PaymentMapper mapper;
    private final NotificationProducer notificationProducer;
    private final PaymentConfirmationProducer paymentConfirmationProducer;
    private  final APIContext context;

//    public Integer createPayment(PaymentRequest request) {
//        var payment= paymentRepository.save(mapper.toPayment(request));
//        notificationProducer.sendNotification(
//                new PaymentNotificationRequest(
//                        request.orderReference(),
//                        request.amount(),
//                        request.paymentMethod(),
//                        request.customer().firstName(),
//                        request.customer().lastName(),
//                        request.customer().email()
//                )
//        );
//        return payment.getId();
//    }

    public CreatedPaymentResponse createPayment(PaymentRequest paymentRequest) throws PayPalRESTException {

        Amount amount=new Amount();
        amount.setCurrency(paymentRequest.currency());
        amount.setTotal(String.format(
                Locale.forLanguageTag(paymentRequest.currency()),"%.2f",paymentRequest.amount()));

        Transaction transaction=new Transaction();
        transaction.setDescription(paymentRequest.description());
        transaction.setAmount(amount);
        transaction.setCustom(paymentRequest.orderId().toString());

        List<Transaction> transactions =new ArrayList<>();
        transactions.add(transaction);

        Payer payer=new Payer();
        payer.setPaymentMethod(paymentRequest.paymentMethod().name());

        Payment payment =new Payment();
        payment.setIntent(paymentRequest.intent());
        payment.setPayer(payer);
        payment.setTransactions(transactions);

        RedirectUrls redirectUrls =new RedirectUrls();
        redirectUrls.setCancelUrl("http://localhost:5000/payment-cancel");
        redirectUrls.setReturnUrl("http://localhost:5000/payment-success");

        payment.setRedirectUrls(redirectUrls);
        var paypalPayment= payment.create(context);
        paymentRepository.save(mapper.toPayment(paymentRequest));
        String approvalUrl = paypalPayment.getLinks().stream()
                .filter(l -> "approval_url".equalsIgnoreCase(l.getRel()))
                .map(com.paypal.api.payments.Links::getHref)
                .findFirst()
                .orElse(null);
        notificationProducer.sendNotification(
                new PaymentNotificationRequest(
                        paymentRequest.orderReference(),
                        paymentRequest.amount(),
                        paymentRequest.paymentMethod(),
                        paymentRequest.customer().firstName(),
                        paymentRequest.customer().lastName(),
                        paymentRequest.customer().email()
                )
        );
        CreatedPaymentResponse createdPaymentResponse= new CreatedPaymentResponse(paypalPayment.getId(), approvalUrl);
        log.info("{} created payment ",createdPaymentResponse);
        return  createdPaymentResponse;
    }

    public ExecutePaymentResponse executePayment(String paymentId, String payerId) throws PayPalRESTException {
        Payment payment=new Payment();
        payment.setId(paymentId);

        PaymentExecution paymentExecution=new PaymentExecution();
        paymentExecution.setPayerId(payerId);
        var paypalPayment= payment.execute(context,paymentExecution);
        String state = paypalPayment.getState(); // e.g., "approved"
        String message = state.equalsIgnoreCase("approved") ? "Payment approved" : "Payment " + state;

        String orderId = paypalPayment.getTransactions().get(0).getCustom();

        ExecutePaymentResponse response= new ExecutePaymentResponse(orderId, state, message);
        paymentConfirmationProducer.sendPaymentConfirmation(response);
        return  response;
    }
}
