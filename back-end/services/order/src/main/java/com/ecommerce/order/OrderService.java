package com.ecommerce.order;

import com.ecommerce.customer.CustomerClient;
import com.ecommerce.exception.BusinessException;
import com.ecommerce.kafka.OrderConfirmation;
import com.ecommerce.kafka.OrderProducer;
import com.ecommerce.orderline.OrderLineRequest;
import com.ecommerce.orderline.OrderLineService;
import com.ecommerce.payment.CreatedPaymentResponse;
import com.ecommerce.payment.PaymentClient;
import com.ecommerce.payment.PaymentClientTemp;
import com.ecommerce.payment.PaymentRequest;
import com.ecommerce.product.ProductClient;
import com.ecommerce.product.PurchaseRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final OrderRepository orderRepository;
    private final OrderMapper mapper;
    private final OrderLineService orderLineService;
    private final OrderProducer orderProducer;
    private final PaymentClient paymentClient;
    private final PaymentClientTemp paymentClientTemp;

    public CreatedPaymentResponse createOrder(OrderRequest request) throws ExecutionException, InterruptedException {

        // check the customer --> OpenFeign
        var customer = this.customerClient.findCustomerById(request.customerId())
                .orElseThrow(() -> new BusinessException("Cannot create order :: No customer exist with customerId"));


        //process order
        var order =mapper.toOrder(request);
        order.setOrderStatus(OrderStatus.ORDER_PENDING);
        this.orderRepository.save(order);

        log.info("Save order,{}",order.getId());
        //persist order lines
        for(PurchaseRequest purchaseRequest : request.products()){
            log.info("OrderLine service,{}",purchaseRequest);
            orderLineService.saveOrderLine(
                    new OrderLineRequest(
                            null,
                            order.getId(),
                            purchaseRequest.productId(),
                            purchaseRequest.quantity()
                    )
            );

        }
        log.info("Done orderline service");

        //start payment processing
        var paymentRequest=new PaymentRequest(
              request.amount(),
              request.currency(),
              request.paymentMethod(),
              order.getId(),
              order.getReference(),
              customer,
              request.intent(),
              request.description()
        );
        CreatedPaymentResponse createdPaymentResponse = paymentClient.requestOrderPayment(paymentRequest);
        log.info("Payment response {}",createdPaymentResponse);
        log.info("payment done");

        // after payment confirmation we reduce the product count in kafka consumer
        // by purchasing the product (calling feign request and sending order-confirmation)


        return createdPaymentResponse;
    }

    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(mapper::fromOrder).collect(Collectors.toList());
    }

    public OrderResponse findById(Integer orderId) {
        return orderRepository.findById(orderId).map(
                mapper::fromOrder
        ).orElseThrow(()-> new EntityNotFoundException("No order found"));
    }

    public long getOrdersCount(LocalDateTime from,LocalDateTime to){

        if (from!=null && to!=null && from.isAfter(to)) {
            throw new BusinessException("'from' date must be before 'to' date");
        }

        LocalDateTime now = LocalDateTime.now();

        if (to == null) {
            to = now;
        }

        if (from == null) {
            from = to.minusMonths(1);
        }

        return orderRepository.getOrdersCount(from,to);
    }

    public List<TopProductSales> getTopProductsSold(LocalDateTime from,LocalDateTime to){
        if (from!=null && to!=null && from.isAfter(to)) {
            throw new BusinessException("'from' date must be before 'to' date");
        }

        LocalDateTime now = LocalDateTime.now();

        if (to == null) {
            to = now;
        }

        if (from == null) {
            from = to.minusMonths(1);
        }

        return orderLineService.getTopProductsSold(from,to);
    }


}
