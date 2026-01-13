
package com.ecommerce.OrderService.services;

import com.ecommerce.OrderService.entity.Order;
import com.ecommerce.OrderService.entity.OrderEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderEventService {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private OrderService orderService;

    private final ObjectMapper objectMapper = new ObjectMapper();



    public void publishOrderCreatedEvent(Order order) throws JsonProcessingException {
        OrderEvent event = new OrderEvent();
        event.setOrderId(order.getOrderId());
        event.setStatus("ORDER_CREATED");
        event.setAmount(order.getTotalAmount());
        event.setUserId(order.getUserId());
        event.setProductId(order.getProductId());
        event.setQuantity(order.getQuantity());
        event.setAddress(order.getAddress());

        String message = objectMapper.writeValueAsString(event);

        // ✅ KafkaTemplate.send() now returns CompletableFuture
        kafkaTemplate.send("order-events", message).whenComplete((result, ex) -> {
            if (ex == null) {
                RecordMetadata metadata = result.getRecordMetadata();
                System.out.println("✅ Sent ORDER_CREATED event: " + message +
                        " to partition: " + metadata.partition() + ", offset: " + metadata.offset());
            } else {
                System.err.println("❌ Failed to send ORDER_CREATED event: " + message +
                        " | Error: " + ex.getMessage());
            }
        });
    }

    /**
     * ✅ Handle Inventory Events
     */
//    @KafkaListener(topics = "inventory-events", groupId = "order-group")
//    public void handleInventoryEvent(String message) throws JsonProcessingException {
//        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
//        if ("STOCK_FAILED".equals(event.getStatus())) {
//            orderService.updateOrderStatus(event.getOrderId(), "CANCELLED", null, null);
//            publishOrderCancelledEvent(event);
//        }
//    }
//
//    /**
//     * ✅ Handle Payment Events
//     */
//    @KafkaListener(topics = "payment-events", groupId = "order-group")
//    public void handlePaymentEvents(String message) throws JsonProcessingException {
//        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
//
//        if ("PAYMENT_CONFIRMED".equals(event.getStatus())) {
//            orderService.updateOrderStatus(event.getOrderId(), null, "SUCCESS", null);
//        } else if ("PAYMENT_FAILED".equals(event.getStatus())) {
//            orderService.updateOrderStatus(event.getOrderId(), "CANCELLED", "FAILED", null);
//            publishOrderCancelledEvent(event);
//        }
//    }
//
//    /**
//     * ✅ Handle Shipment Events
//     */
//    @KafkaListener(topics = "shipment-events", groupId = "order-group")
//    public void handleShipmentEvents(String message) throws JsonProcessingException {
//        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
//
//        if ("SHIPMENT_SCHEDULED".equals(event.getStatus())) {
//            orderService.updateOrderStatus(event.getOrderId(), null, null, "SUCCESS");
//        } else if ("SHIPMENT_FAILED".equals(event.getStatus())) {
//            orderService.updateOrderStatus(event.getOrderId(), "CANCELLED", null, "FAILED");
//            publishOrderCancelledEvent(event);
//        }
//    }

    /**
     * ✅ Publish ORDER_CANCELLED for Compensation
     */


//
@KafkaListener(topics = "order-events", groupId = "order-group")
public void handleOrderCancelled(String message) throws JsonProcessingException {
    OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
    if ("ORDER_CANCELLED".equals(event.getStatus())) {
        orderService.updateOrderStatus(event.getOrderId(), "CANCELLED", null, null);
        System.out.println("✅ Global rollback: Order forcibly cancelled for " + event.getOrderId());
        // ❌ Do NOT call paymentService here
    }
}


    @KafkaListener(topics = "inventory-events", groupId = "order-group")
    public void handleInventoryCancelled(String message) throws JsonProcessingException {
        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
        if ("INVENTORY_CANCELLED".equals(event.getStatus())) {
            orderService.updateOrderStatus(event.getOrderId(), "CANCELLED", null, null);
            System.out.println("✅ Order marked as CANCELLED for " + event.getOrderId());
        }
    }


}
