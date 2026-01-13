package com.ecommerce.OrderService;


import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.entity.OrderEvent;
import com.ecommerce.OrderService.services.OrderEventService;
import com.ecommerce.OrderService.services.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.Callback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderEventServiceTest {

    @InjectMocks
    private OrderEventService orderEventService;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private OrderService orderService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        objectMapper = new ObjectMapper();
    }

    @Test
    void testPublishOrderCreatedEvent() throws Exception {
        // Arrange
        Order order = new Order();
        order.setOrderId("O123");
        order.setTotalAmount(500.0);
        order.setUserId("U1");
        order.setProductId("P1");
        order.setQuantity(2);
        order.setAddress("Pune");

        CompletableFuture future = CompletableFuture.completedFuture(mock(org.springframework.kafka.support.SendResult.class));
        when(kafkaTemplate.send(eq("order-events"), any(String.class))).thenReturn(future);

        // Act
        orderEventService.publishOrderCreatedEvent(order);

        // Assert
        verify(kafkaTemplate, times(1)).send(eq("order-events"), any(String.class));
    }

    @Test
    void testHandleInventoryEvent_stockFailed() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O123");
        event.setStatus("STOCK_FAILED");
        String message = objectMapper.writeValueAsString(event);

        CompletableFuture future = CompletableFuture.completedFuture(mock(org.springframework.kafka.support.SendResult.class));
        when(kafkaTemplate.send(eq("order-events"), any(String.class))).thenReturn(future);

        // Act
        orderEventService.handleInventoryEvent(message);

        // Assert
        verify(orderService).updateOrderStatus(eq("O123"), eq("CANCELLED"), isNull(), isNull());
        verify(kafkaTemplate).send(eq("order-events"), any(String.class));
    }

    @Test
    void testHandlePaymentEvents_paymentConfirmed() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O123");
        event.setStatus("PAYMENT_CONFIRMED");
        String message = objectMapper.writeValueAsString(event);

        // Act
        orderEventService.handlePaymentEvents(message);

        // Assert
        verify(orderService).updateOrderStatus(eq("O123"), isNull(), eq("SUCCESS"), isNull());
    }

    @Test
    void testHandlePaymentEvents_paymentFailed() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O123");
        event.setStatus("PAYMENT_FAILED");
        String message = objectMapper.writeValueAsString(event);

        CompletableFuture future = CompletableFuture.completedFuture(mock(org.springframework.kafka.support.SendResult.class));
        when(kafkaTemplate.send(eq("order-events"), any(String.class))).thenReturn(future);

        // Act
        orderEventService.handlePaymentEvents(message);

        // Assert
        verify(orderService).updateOrderStatus(eq("O123"), eq("CANCELLED"), eq("FAILED"), isNull());
        verify(kafkaTemplate).send(eq("order-events"), any(String.class));
    }

    @Test
    void testHandleShipmentEvents_shipmentScheduled() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O123");
        event.setStatus("SHIPMENT_SCHEDULED");
        String message = objectMapper.writeValueAsString(event);

        // Act
        orderEventService.handleShipmentEvents(message);

        // Assert
        verify(orderService).updateOrderStatus(eq("O123"), isNull(), isNull(), eq("SUCCESS"));
    }

    @Test
    void testHandleShipmentEvents_shipmentFailed() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O123");
        event.setStatus("SHIPMENT_FAILED");
        String message = objectMapper.writeValueAsString(event);

        CompletableFuture future = CompletableFuture.completedFuture(mock(org.springframework.kafka.support.SendResult.class));
        when(kafkaTemplate.send(eq("order-events"), any(String.class))).thenReturn(future);

        // Act
        orderEventService.handleShipmentEvents(message);

        // Assert
        verify(orderService).updateOrderStatus(eq("O123"), eq("CANCELLED"), isNull(), eq("FAILED"));
        verify(kafkaTemplate).send(eq("order-events"), any(String.class));
    }
}

