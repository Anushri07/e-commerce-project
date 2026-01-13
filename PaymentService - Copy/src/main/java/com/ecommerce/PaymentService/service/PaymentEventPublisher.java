package com.ecommerce.PaymentService.service;


import com.ecommerce.PaymentService.entity.OrderEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventPublisher {
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void publishPaymentEvent(OrderEvent event) throws JsonProcessingException {
        String message = new ObjectMapper().writeValueAsString(event);
        kafkaTemplate.send("payment-events", message);
    }
}
