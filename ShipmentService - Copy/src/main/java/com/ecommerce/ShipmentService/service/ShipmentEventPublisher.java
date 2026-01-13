
package com.ecommerce.ShipmentService.service;

import com.ecommerce.ShipmentService.entity.OrderEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ShipmentEventPublisher {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void publishShipmentEvent(OrderEvent event) throws JsonProcessingException {
        String message = objectMapper.writeValueAsString(event);
        kafkaTemplate.send("shipment-events", message);
    }


    // Publish SHIPMENT_FAILED event
    private void publishShipmentFailedEvent(OrderEvent event) throws JsonProcessingException {
        event.setStatus("SHIPMENT_FAILED");
        String message = objectMapper.writeValueAsString(event);

        kafkaTemplate.send("shipment-events", message).whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("✅ Sent SHIPMENT_FAILED event: " + message);
            } else {
                System.err.println("❌ Failed to send SHIPMENT_FAILED event: " + ex.getMessage());
            }
        });
    }

}


