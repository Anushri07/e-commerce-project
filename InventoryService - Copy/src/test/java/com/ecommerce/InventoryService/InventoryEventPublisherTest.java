package com.ecommerce.InventoryService;


import com.ecommerce.InventoryService.entity.OrderEvent;
import com.ecommerce.InventoryService.service.InventoryEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InventoryEventPublisherTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @InjectMocks
    private InventoryEventPublisher eventPublisher;


    @Test
    void testPublishInventoryEvent() throws Exception {
        OrderEvent event = new OrderEvent();
        event.setOrderId("O1");
        event.setStatus("STOCK_RESERVED");

        eventPublisher.publishInventoryEvent(event);

        // Verify that KafkaTemplate.send() was called with the topic and any JSON string
        verify(kafkaTemplate, times(1)).send(eq("inventory-events"), anyString());
    }

}

