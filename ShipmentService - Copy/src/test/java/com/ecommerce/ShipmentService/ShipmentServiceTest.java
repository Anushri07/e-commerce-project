package com.ecommerce.ShipmentService;


import com.ecommerce.ShipmentService.entity.Shipment;
import com.ecommerce.ShipmentService.exceptions.ShipmentCreationException;
import com.ecommerce.ShipmentService.repository.ShipmentRepository;
import com.ecommerce.ShipmentService.service.ShipmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ShipmentServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @InjectMocks
    private ShipmentService shipmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void testCreateShipment() {
        // Arrange
        Shipment shipment = new Shipment();
        shipment.setShipmentId("SHIP123");
        shipment.setAddress("Pune");

        when(shipmentRepository.save(any(Shipment.class))).thenReturn(shipment);

        // Act
        Shipment result = shipmentService.createShipment(shipment);

        // Assert
        assertNotNull(result);
        assertEquals("SHIP123", result.getShipmentId());
        verify(shipmentRepository, times(1)).save(shipment);
    }


    @Test
void testCreateShipment_InvalidAddress() {
    Shipment shipment = new Shipment();
    shipment.setAddress("");

    assertThrows(ShipmentCreationException.class, () -> shipmentService.createShipment(shipment));
}

@Test
void testUpdateShipmentStatus() {
    Shipment shipment = new Shipment();
    shipment.setShipmentId("SHIP123");
    shipment.setStatus("PENDING");

    when(shipmentRepository.findById("SHIP123")).thenReturn(Optional.of(shipment));
    when(shipmentRepository.save(any(Shipment.class))).thenReturn(shipment);

    Shipment updated = shipmentService.updateShipmentStatus("SHIP123", "SHIPPED");
    assertEquals("SHIPPED", updated.getStatus());
}
}


