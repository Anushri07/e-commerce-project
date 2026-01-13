package com.ecommerce.ShipmentService;



import com.ecommerce.ShipmentService.entity.OrderEvent;
import com.ecommerce.ShipmentService.entity.Shipment;
import com.ecommerce.ShipmentService.service.ShipmentEventListener;
import com.ecommerce.ShipmentService.service.ShipmentEventPublisher;
import com.ecommerce.ShipmentService.service.ShipmentService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

class ShipmentEventListenerTest {

    @Mock
   private ShipmentService shipmentService;

    @Mock
    private ShipmentEventPublisher eventPublisher;

    @InjectMocks
    private ShipmentEventListener eventListener;



    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void testConsumePaymentEvent_ShipmentScheduled() throws JsonProcessingException {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("ORD123");
        event.setStatus("PAYMENT_CONFIRMED");
        event.setAddress("Pune");

        String message = objectMapper.writeValueAsString(event); // Convert event to JSON

        // Act
        eventListener.consumePaymentEvent(message);

        // Assert
        verify(shipmentService, times(1)).createShipment(any(Shipment.class));
        verify(eventPublisher, times(1)).publishShipmentEvent(any(OrderEvent.class));
    }


    @Test
    void testConsumePaymentEvent_InvalidAddress() throws JsonProcessingException {
        OrderEvent event = new OrderEvent();
        event.setOrderId("ORD123");
        event.setStatus("PAYMENT_CONFIRMED");
        event.setAddress(""); // Invalid address

        String message = objectMapper.writeValueAsString(event);

        eventListener.consumePaymentEvent(message);

        verify(shipmentService, never()).createShipment(any());
        verify(eventPublisher, times(1)).publishShipmentEvent(any(OrderEvent.class));
    }
}

