package com.jsp.ecom_app.controller;

import com.jsp.ecom_app.dto.PaymentRequest;
import com.jsp.ecom_app.entity.Order;
import com.jsp.ecom_app.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/{userId}")
    public ResponseEntity<java.util.List<Order>> findOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.findOrdersByUser(userId));
    }

    @GetMapping("/{userId}/{orderId}")
    public ResponseEntity<Order> findOrderByUser(@PathVariable Long userId, @PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.findOrderByUser(userId, orderId));
    }

    @PostMapping("/{userId}")
    public ResponseEntity<Order> createOrder
            (@PathVariable Long userId, @RequestParam String address){

        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(userId,address));
    }
    @PostMapping("/{userId}/{orderId}")
    public ResponseEntity<Order> placeOrder(@PathVariable Long userId, @PathVariable Long orderId,@RequestBody PaymentRequest paymentRequest){
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.placeOrder(userId,orderId,paymentRequest));
    }
}
