package com.ecommerce.payment.payment_confirmation;

import com.ecommerce.payment.ExecutePaymentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class PaymentConfirmationProducer {

    private  final KafkaTemplate<String, ExecutePaymentResponse> kafkaTemplate;

    public void sendPaymentConfirmation(ExecutePaymentResponse response){
        log.info("Sending payment confirmation");
        Message<ExecutePaymentResponse> message= MessageBuilder.withPayload(response)
                .setHeader(KafkaHeaders.TOPIC,"payment-confirmation-topic")
                .build();
        kafkaTemplate.send(message);
    }
}
