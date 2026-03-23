package com.ecommerce.order;

import com.ecommerce.payment.CreatedPaymentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<CreatedPaymentResponse> createOrder(@RequestBody @Valid
                                               OrderRequest request) throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> findAll(){
        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/{order-id}")
    public ResponseEntity<OrderResponse> findById(@PathVariable("order-id") Integer orderId){
        return ResponseEntity.ok(orderService.findById(orderId));
    }

    @GetMapping("/getCount")
    public ResponseEntity<Long> getOrdersCount(@RequestParam(value = "from",required = false)LocalDateTime from ,
                                               @RequestParam(value = "to",required = false) LocalDateTime to){
        return ResponseEntity.ok(orderService.getOrdersCount(from,to));
    }

    @GetMapping("/topProducts")
    public ResponseEntity<List<TopProductSales>> getTopProductsSold(@RequestParam(value = "from",required = false)
                                                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                                    LocalDateTime from,
                                                                    @RequestParam(value = "to",required = false)
                                                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                                                                    LocalDateTime to){
        return ResponseEntity.ok(orderService.getTopProductsSold(from,to));
    }
}
