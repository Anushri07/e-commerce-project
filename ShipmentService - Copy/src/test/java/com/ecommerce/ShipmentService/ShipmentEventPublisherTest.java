package com.ecommerce.ShipmentService;



import com.ecommerce.ShipmentService.entity.OrderEvent;
import com.ecommerce.ShipmentService.service.ShipmentEventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.Mockito.*;

class ShipmentEventPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private ShipmentEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testPublishShipmentEvent() throws JsonProcessingException {
        OrderEvent event = new OrderEvent();
        event.setOrderId("ORD123");
        event.setStatus("SHIPMENT_SCHEDULED");

        eventPublisher.publishShipmentEvent(event);

        verify(kafkaTemplate, times(1)).send(eq("shipment-events"), anyString());
    }
}

