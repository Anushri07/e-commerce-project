package com.ecommerce.PaymentService;


import com.ecommerce.PaymentService.entity.OrderEvent;
import com.ecommerce.PaymentService.entity.Payment;
import com.ecommerce.PaymentService.service.PaymentEventListener;
import com.ecommerce.PaymentService.service.PaymentEventPublisher;
import com.ecommerce.PaymentService.service.PaymentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

class PaymentEventListenerTest {

    @Mock
    private PaymentService paymentService;

    @Mock
    private PaymentEventPublisher eventPublisher;

    @InjectMocks
    private PaymentEventListener eventListener;

    private final ObjectMapper objectMapper = new ObjectMapper();


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testConsumeInventoryEvent_PaymentConfirmed() throws JsonProcessingException {
        OrderEvent event = new OrderEvent();
        event.setOrderId("ORD123");
        event.setStatus("STOCK_RESERVED");
        event.setAmount(100.0);

        String message = objectMapper.writeValueAsString(event);

        eventListener.consumeInventoryEvent(message);

        verify(paymentService, times(1)).createPayment(any(Payment.class));
        verify(eventPublisher, times(1)).publishPaymentEvent(any(OrderEvent.class));
    }

    @Test
    void testHandleOrderCancelled() throws JsonProcessingException {
        OrderEvent event = new OrderEvent();
        event.setOrderId("ORD123");
        event.setStatus("ORDER_CANCELLED");

        String message = objectMapper.writeValueAsString(event);


        eventListener.handleOrderCancelled(message);

        verify(paymentService, times(1)).refundPayment("ORD123");
    }
}

