package com.ecommerce.InventoryService.service;


import com.ecommerce.InventoryService.entity.OrderEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class InventoryEventPublisher {
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void publishInventoryEvent(OrderEvent event) throws JsonProcessingException {
        String message = new ObjectMapper().writeValueAsString(event);
        kafkaTemplate.send("inventory-events", message);

    }
}
