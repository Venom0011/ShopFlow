package com.ecommerce.product;

import com.ecommerce.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductClient {

    @Value("${application.config.product-url}")
    private String productUrl;

    private final RestTemplate restTemplate;

    public List<PurchaseResponse> purchaseProduct(List<PurchaseRequest> requestList){
        HttpHeaders headers=new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<List<PurchaseRequest>> requestEntity=new HttpEntity<>(requestList,headers);
        ParameterizedTypeReference<List<PurchaseResponse>> responsType=
                new ParameterizedTypeReference<>(){};
        ResponseEntity<List<PurchaseResponse>> responseEntity=restTemplate.exchange(
                productUrl+"/purchase",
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
