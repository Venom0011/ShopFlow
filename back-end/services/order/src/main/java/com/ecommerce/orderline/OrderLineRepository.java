package com.ecommerce.orderline;

import com.ecommerce.order.TopProductSales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderLineRepository extends JpaRepository<OrderLine,Integer> {
    List<OrderLine> findAllByOrderId(Integer orderId);

    @Query(" SELECT new com.ecommerce.order.TopProductSales(o1.productId, SUM(o1.quantity)) " +
            " FROM OrderLine o1 JOIN Order o ON o1.order.id = o.id " +
            " WHERE o.createdAt BETWEEN :from AND :to " +
            " GROUP BY o1.productId ORDER BY SUM(o1.quantity) DESC ")
    List<TopProductSales> getTopProductSales(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
