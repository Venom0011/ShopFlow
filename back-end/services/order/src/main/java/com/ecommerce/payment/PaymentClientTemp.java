package com.ecommerce.payment;

import com.ecommerce.exception.BusinessException;
import com.ecommerce.product.PurchaseRequest;
import com.ecommerce.product.PurchaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RequiredArgsConstructor
@Service
public class PaymentClientTemp {

    @Value("${application.config.payment-url}")
    private  String paymentUrl;
    private  final RestTemplate restTemplate;
    public CreatedPaymentResponse requestPayment(PaymentRequest paymentRequest){
        HttpHeaders headers=new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<PaymentRequest> requestEntity=new HttpEntity<>(paymentRequest,headers);
        ParameterizedTypeReference<CreatedPaymentResponse> responsType=
                new ParameterizedTypeReference<>(){};
        ResponseEntity<CreatedPaymentResponse> responseEntity=restTemplate.exchange(
                paymentUrl,
                HttpMethod.POST,
                requestEntity,
                responsType
        );
        if(responseEntity.getStatusCode().isError()) {
            throw  new BusinessException("Error ocurred while processing the product purchase"+ responseEntity.getStatusCode());
        }
        return  responseEntity.getBody();
    }
}
