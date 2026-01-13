
package com.ecommerce.OrderService.services;

import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.exceptions.OrderCreationException;
import com.ecommerce.OrderService.exceptions.OrderNotFoundException;
import com.ecommerce.OrderService.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // ✅ Create Order
    public Order createOrder(Order order) {
        if (order.getTotalAmount() <= 0) {
            throw new OrderCreationException("Total amount must be greater than zero");
        }
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        order.setStatus("CREATED");
        order.setPaymentStatus("PENDING");
        order.setShipmentStatus("PENDING");
        return orderRepository.save(order);
    }

    // ✅ Get All Orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ✅ Get Order by ID
    public Optional<Order> getOrderById(String orderId) {
        return orderRepository.findById(orderId);
    }

    // ✅ Update Order Status
    public Order updateOrderStatus(String orderId, String status, String paymentStatus, String shipmentStatus) {
        return orderRepository.findById(orderId)
                .map(existing -> {
                    if (status != null) existing.setStatus(status);
                    if (paymentStatus != null) existing.setPaymentStatus(paymentStatus);
                    if (shipmentStatus != null) existing.setShipmentStatus(shipmentStatus);
                    existing.setUpdatedAt(LocalDateTime.now());
                    return orderRepository.save(existing);
                }).orElseThrow(() -> new OrderNotFoundException("Order not found with ID: " + orderId));
    }

    // ✅ Delete Order
    public void deleteOrder(String orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new OrderNotFoundException("Order not found with ID: " + orderId);
        }
        orderRepository.deleteById(orderId);
    }

    public void publishEvent(String message, String topic) {
        kafkaTemplate.send(topic, message);
        System.out.println("Published event to topic [" + topic + "]: " + message);

    }
}
