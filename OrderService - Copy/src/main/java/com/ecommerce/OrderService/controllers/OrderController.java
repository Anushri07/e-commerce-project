package com.ecommerce.OrderService.controllers;

import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.exceptions.OrderCreationException;
import com.ecommerce.OrderService.exceptions.OrderNotFoundException;
import com.ecommerce.OrderService.services.OrderEventService;
import com.ecommerce.OrderService.services.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderEventService orderEventService;

    public OrderController(OrderService orderService, OrderEventService orderEventService) {
        this.orderService = orderService;
        this.orderEventService =  orderEventService;
    }


    // ✅ Create Order

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) throws JsonProcessingException {
        Order createdOrder = orderService.createOrder(order);
        orderEventService.publishOrderCreatedEvent(createdOrder); // ✅ Publish event
        return ResponseEntity.ok(createdOrder);
    }


    @GetMapping
    ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    // ✅ Get Order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable String id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + id));
    }

    // ✅ Update Order Status (for Saga steps)
    @PatchMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable String id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) String shipmentStatus) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status, paymentStatus, shipmentStatus));
    }

    // ✅ Delete Order
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable String id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
