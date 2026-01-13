package com.ecommerce.InventoryService.service;


import com.ecommerce.InventoryService.entity.OrderEvent;
import com.ecommerce.InventoryService.entity.Product;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class InventoryEventListener {
    @Autowired
    private ProductService productService;
    @Autowired
    private InventoryEventPublisher eventPublisher;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @PostConstruct
    public void init() {
        System.out.println("✅ Inventory Service Kafka Listener initialized");
    }




    @KafkaListener(topics = "order-events", groupId = "inventory-group")
    public void consumeOrderEvent(String message) throws Exception {
        System.out.println("📥 Received ORDER_CREATED message: " + message);

        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
        System.out.println("✅ Parsed OrderEvent: " + event);

        if ("ORDER_CREATED".equals(event.getStatus())) {
            Optional<Product> productOpt = productService.getProductById(event.getProductId());
            System.out.println("🔍 Checking product: " + event.getProductId());

            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                System.out.println("📦 Current stock: " + product.getStockQuantity());

                if (product.getStockQuantity() >= event.getQuantity()) {
                    product.setStockQuantity(product.getStockQuantity() - event.getQuantity());
                    productService.saveProduct(product);
                    System.out.println("✅ Stock reserved for order: " + event.getOrderId());
                    event.setStatus("STOCK_RESERVED");
                } else {
                    System.out.println("❌ Stock insufficient for order: " + event.getOrderId());
                    event.setStatus("STOCK_FAILED");
                }
            } else {
                System.out.println("❌ Product not found: " + event.getProductId());
                event.setStatus("STOCK_FAILED");
            }

            System.out.println("📤 Publishing inventory event: " + event.getStatus());
            eventPublisher.publishInventoryEvent(event);
        }
    }

//
//    @KafkaListener(topics = "order-events", groupId = "inventory-group")
//    public void handleOrderCancelled(String message) throws Exception {
////        System.out.println("📥 Received message in Inventory Service: " + message);
//        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
//        System.out.println("📥 Received message in Inventory Service: " + message);
//        if ("ORDER_CANCELLED".equalsIgnoreCase(event.getStatus().trim())) {
//            productService.releaseStock(event.getProductId(), event.getQuantity());
//            System.out.println("✅ Compensation: Stock released for order " + event.getOrderId());
//        }
//    }


@KafkaListener(topics = "inventory-events", groupId = "inventory-group")
public void handlePaymentCancelled(String message) throws JsonProcessingException {
    OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
    if ("PAYMENT_CANCELLED".equals(event.getStatus())) {
        productService.releaseStock(event.getProductId(), event.getQuantity());
        System.out.println("✅ Compensation: Stock released for order " + event.getOrderId());

        event.setStatus("INVENTORY_CANCELLED");
        kafkaTemplate.send("inventory-events", objectMapper.writeValueAsString(event));
        System.out.println("✅ Published INVENTORY_CANCELLED event for order " + event.getOrderId());
    }
}





}

