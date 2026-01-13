package com.ecommerce.PaymentService;


import com.ecommerce.PaymentService.entity.OrderEvent;
import com.ecommerce.PaymentService.service.PaymentEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.*;

class PaymentEventPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private PaymentEventPublisher eventPublisher;

    public PaymentEventPublisherTest() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testPublishPaymentEvent() throws JsonProcessingException {
        OrderEvent event = new OrderEvent();
        event.setOrderId("ORD123");
        event.setStatus("PAYMENT_CONFIRMED");

        eventPublisher.publishPaymentEvent(event);

        verify(kafkaTemplate, times(1)).send(eq("payment-events"), anyString());
    }
}

