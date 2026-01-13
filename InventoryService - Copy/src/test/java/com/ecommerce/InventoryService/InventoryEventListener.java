package com.ecommerce.InventoryService;


import com.ecommerce.InventoryService.entity.OrderEvent;
import com.ecommerce.InventoryService.entity.Product;
import com.ecommerce.InventoryService.service.InventoryEventListener;
import com.ecommerce.InventoryService.service.InventoryEventPublisher;
import com.ecommerce.InventoryService.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryEventListenerTest {

    @Mock
    private ProductService productService;

    @Mock
    private InventoryEventPublisher eventPublisher;

    @InjectMocks
    private InventoryEventListener eventListener;
    ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void testConsumeOrderEvent_StockReserved() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O1");
        event.setStatus("ORDER_CREATED");
        event.setProductId("P1");
        event.setQuantity(2);

        Product product = new Product();
        product.setProductId("P1");
        product.setStockQuantity(10);

        when(productService.getProductById("P1")).thenReturn(Optional.of(product));

        String message = objectMapper.writeValueAsString(event);

        // Act
        eventListener.consumeOrderEvent(message);

        // Assert
        verify(productService, times(1)).saveProduct(any(Product.class));
        verify(eventPublisher, times(1)).publishInventoryEvent(any(OrderEvent.class));
    }

    @Test
    void testConsumeOrderEvent_StockFailed() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O1");
        event.setStatus("ORDER_CREATED");
        event.setProductId("P1");
        event.setQuantity(20);

        Product product = new Product();
        product.setProductId("P1");
        product.setStockQuantity(5);

        when(productService.getProductById("P1")).thenReturn(Optional.of(product));

        String message = objectMapper.writeValueAsString(event);

        // Act
        eventListener.consumeOrderEvent(message);

        // Assert
        verify(eventPublisher, times(1)).publishInventoryEvent(any(OrderEvent.class));
        verify(productService, never()).saveProduct(any(Product.class));
    }

    @Test
    void testHandleOrderCancelled() throws Exception {
        // Arrange
        OrderEvent event = new OrderEvent();
        event.setOrderId("O1");
        event.setStatus("ORDER_CANCELLED");
        event.setProductId("P1");
        event.setQuantity(5);

        String message = objectMapper.writeValueAsString(event);

        // Act
        eventListener.handleOrderCancelled(message);

        // Assert
        verify(productService, times(1)).releaseStock("P1", 5);
    }
}

