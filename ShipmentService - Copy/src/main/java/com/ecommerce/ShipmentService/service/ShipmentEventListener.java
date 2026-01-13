
package com.ecommerce.ShipmentService.service;

import com.ecommerce.ShipmentService.entity.OrderEvent;
import com.ecommerce.ShipmentService.entity.Shipment;
import com.ecommerce.ShipmentService.exceptions.ShipmentCreationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service

public class ShipmentEventListener {

    @Autowired
    private ShipmentService shipmentService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${simulate.shipmentFailure:false}")
    private boolean simulateShipmentFailure;

    @KafkaListener(topics = "payment-events", groupId = "shipment-group")
    public void handlePaymentConfirmed(String message) throws JsonProcessingException {
        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);

        if ("PAYMENT_CONFIRMED".equals(event.getStatus())) {
            try {
                if (simulateShipmentFailure) {
                    System.out.println("⚠ Simulated failure in Shipment Service for order " + event.getOrderId());

                    event.setStatus("SHIPMENT_FAILED");
                    kafkaTemplate.send("shipment-events", objectMapper.writeValueAsString(event));
                    System.out.println("✅ Published SHIPMENT_FAILED event for order " + event.getOrderId());

                    // Compensation: rollback to Payment
                    event.setStatus("SHIPMENT_CANCELLED");
                    kafkaTemplate.send("payment-events", objectMapper.writeValueAsString(event));
                    System.out.println("✅ Published SHIPMENT_CANCELLED event for rollback of order " + event.getOrderId());

                    return;
                }

                // Normal flow
                shipmentService.scheduleShipment(event.getOrderId(), event.getAddress());
                event.setStatus("SHIPMENT_SCHEDULED");
                kafkaTemplate.send("shipment-events", objectMapper.writeValueAsString(event));
                System.out.println("✅ Shipment scheduled for order " + event.getOrderId());

            } catch (Exception ex) {
                System.err.println("❌ Error in Shipment Service: " + ex.getMessage());
            }
        }
    }
}

