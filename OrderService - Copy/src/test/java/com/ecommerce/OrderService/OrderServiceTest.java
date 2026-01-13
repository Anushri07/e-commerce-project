
package com.ecommerce.OrderService;


import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.exceptions.OrderCreationException;
import com.ecommerce.OrderService.exceptions.OrderNotFoundException;
import com.ecommerce.OrderService.repository.OrderRepository;
import com.ecommerce.OrderService.services.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Equals;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testCreateOrder_Success() {
        Order order = new Order();
        order.setOrderId("123");
        order.setTotalAmount(100);

        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Order result = orderService.createOrder(order);

        assertEquals("CREATED", result.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testCreateOrder_InvalidAmount() {
        Order order = new Order();
        order.setTotalAmount(0);

        assertThrows(OrderCreationException.class, () -> orderService.createOrder(order));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testGetAllOrders() {
        Order order1 = new Order();
        order1.setOrderId("123");
        Order order2 = new Order();
        order2.setOrderId("456");

        when(orderRepository.findAll()).thenReturn(Arrays.asList(order1, order2));

        List<Order> orders = orderService.getAllOrders();

        assertEquals(2, orders.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void testGetOrderById_Found() {
        Order order = new Order();
        order.setOrderId("123");

        when(orderRepository.findById("123")).thenReturn(Optional.of(order));

        Optional<Order> result = orderService.getOrderById("123");

        assertTrue(result.isPresent());
        assertEquals("123", result.get().getOrderId());
    }

    @Test
    void testGetOrderById_NotFound() {
        when(orderRepository.findById("999")).thenReturn(Optional.empty());

        Optional<Order> result = orderService.getOrderById("999");

        assertFalse(result.isPresent());
    }

    @Test
    void testUpdateOrderStatus_Success() {
        Order existingOrder = new Order();
        existingOrder.setOrderId("123");
        existingOrder.setStatus("CREATED");

        when(orderRepository.findById("123")).thenReturn(Optional.of(existingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(existingOrder);

        Order updatedOrder = orderService.updateOrderStatus("123", "SHIPPED", "PAID", "DELIVERED");

        assertEquals("SHIPPED", updatedOrder.getStatus());
        assertEquals("PAID", updatedOrder.getPaymentStatus());
        assertEquals("DELIVERED", updatedOrder.getShipmentStatus());
        verify(orderRepository, times(1)).save(existingOrder);
    }

    @Test
    void testUpdateOrderStatus_NotFound() {
        when(orderRepository.findById("999")).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () ->
                orderService.updateOrderStatus("999", "SHIPPED", null, null));
    }

    @Test
    void testDeleteOrder_Success() {
        when(orderRepository.existsById("123")).thenReturn(true);

        orderService.deleteOrder("123");

        verify(orderRepository, times(1)).deleteById("123");
    }

    @Test
    void testDeleteOrder_NotFound() {
        when(orderRepository.existsById("999")).thenReturn(false);

        assertThrows(OrderNotFoundException.class, () -> orderService.deleteOrder("999"));
        verify(orderRepository, never()).deleteById("999");
    }
}

//    @Test
//    void testPublishEvent() {
//        String message = "{\"orderId\":\"123\"}";
//        String topic = "order-events";
//
//        orderService.publishEvent(message, topic);
//
//        verify(kafkaTemplate, times(1)).send(topic, message);
//    }
//}



// Add your test methods here to test OrderService functionalities

