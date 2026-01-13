
package com.ecommerce.PaymentService.service;

import com.ecommerce.PaymentService.entity.OrderEvent;
import com.ecommerce.PaymentService.entity.Payment;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventListener {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

//    @Value("${simulate.paymentFailure:false}")
    private boolean simulateFailure=false;

    @KafkaListener(topics = "inventory-events", groupId = "payment-group")
    public void handleInventoryEvent(String message) throws JsonProcessingException {
        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);

        if ("STOCK_RESERVED".equals(event.getStatus())) {
            try {
                if (simulateFailure) {
                    System.out.println("⚠ Simulated failure in Payment Service for order " + event.getOrderId());

                    // Publish PAYMENT_FAILED
                    event.setStatus("PAYMENT_FAILED");
                    kafkaTemplate.send("payment-events", objectMapper.writeValueAsString(event));
                    System.out.println("✅ Published PAYMENT_FAILED event for order " + event.getOrderId());

                    // Compensation: refund and rollback
                    paymentService.refundPayment(event.getOrderId());
                    event.setStatus("PAYMENT_CANCELLED");
                    kafkaTemplate.send("inventory-events", objectMapper.writeValueAsString(event));
                    System.out.println("✅ Published PAYMENT_CANCELLED event to inventory-events for order " + event.getOrderId());

                    return;
                }

                // Normal flow
                paymentService.processPayment(event.getOrderId(), event.getAmount());
                event.setStatus("PAYMENT_CONFIRMED");
                kafkaTemplate.send("payment-events", objectMapper.writeValueAsString(event));
                System.out.println("✅ Payment confirmed for order " + event.getOrderId());

            } catch (Exception ex) {
                System.err.println("❌ Error in Payment Service: " + ex.getMessage());
            }
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "payment-group")
    public void handleShipmentCancelled(String message) throws JsonProcessingException {
        OrderEvent event = objectMapper.readValue(message, OrderEvent.class);

        if ("SHIPMENT_CANCELLED".equals(event.getStatus())) {
            // Compensation: refund payment
            paymentService.refundPayment(event.getOrderId());
            System.out.println("✅ Compensation: Payment refunded due to shipment cancellation for order " + event.getOrderId());

            // Optionally emit PAYMENT_REFUNDED (if you want a distinct event)
            event.setStatus("PAYMENT_REFUNDED");
            kafkaTemplate.send("payment-events", objectMapper.writeValueAsString(event));
            System.out.println("✅ Published PAYMENT_REFUNDED for order " + event.getOrderId());
        }
    }
}


