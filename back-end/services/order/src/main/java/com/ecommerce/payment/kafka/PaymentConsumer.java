package com.ecommerce.payment.kafka;

import com.ecommerce.customer.CustomerClient;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.kafka.OrderConfirmation;
import com.ecommerce.kafka.OrderProducer;
import com.ecommerce.order.Order;
import com.ecommerce.order.OrderRepository;
import com.ecommerce.order.OrderStatus;
import com.ecommerce.orderline.OrderLineRepository;
import com.ecommerce.product.ProductClient;
import com.ecommerce.product.PurchaseRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class PaymentConsumer {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;
    private  final CustomerClient customerClient;
    private final OrderLineRepository orderLineRepository;
    private final ProductClient productClient;

    @KafkaListener(topics = "payment-confirmation-topic")
    public void consumePaymentDoneResponse(ExecutePaymentResponse response){
        log.info("consume payment done {}",response);
        Order order=orderRepository.findById(Integer.valueOf(response.paymentId()))
                .orElseThrow(()->new BusinessException("Order not found"));
        if("approved".equalsIgnoreCase(response.state())){
            order.setOrderStatus(OrderStatus.ORDER_CONFIRMED);
            orderRepository.save(order);

            var customer = this.customerClient.findCustomerById(order.getCustomerId())
                    .orElseThrow(() -> new BusinessException("Cannot create order :: No customer exist with customerId"));

            var orderLines=this.orderLineRepository.findAllByOrderId(Integer.valueOf(response.paymentId()));

            var products = orderLines.stream()
                    .map(ol -> new PurchaseRequest(ol.getProductId(), ol.getQuantity()))
                    .collect(Collectors.toList());

            var purchaseProducts = this.productClient.purchaseProduct(products);

            orderProducer.sendOrderConfirmation(
                    new OrderConfirmation(
                            order.getReference(),
                            order.getTotalAmount(),
                            order.getPaymentMethod(),
                            customer,
                            purchaseProducts)
            );
        }else{
            order.setOrderStatus(OrderStatus.ORDER_FAILED);
            orderRepository.save(order);
        }
    }
}
