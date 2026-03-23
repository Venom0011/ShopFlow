package com.ecommerce.orderline;

import com.ecommerce.order.Order;
import com.ecommerce.order.TopProductSales;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderLineService {
    private final OrderLineRepository repository;
    private final OrderLineMapper mapper;
    private final EntityManager entityManager;

    public Integer saveOrderLine(OrderLineRequest orderLineRequest) {
        Order orderRef = entityManager.getReference(Order.class, orderLineRequest.orderId());

        OrderLine orderLine = mapper.toOrderLine(orderLineRequest);
        orderLine.setOrder(orderRef);

        return repository.save(orderLine).getId();
    }

    public List<OrderLineResponse> findAllByOrderId(Integer orderId) {
        return repository.findAllByOrderId(orderId).stream()
                .map(mapper::toOrderLineResponse)
                .collect(Collectors.toList());
    }

    public List<TopProductSales> getTopProductsSold(LocalDateTime from, LocalDateTime to){
        return repository.getTopProductSales(from,to);
    }
}
