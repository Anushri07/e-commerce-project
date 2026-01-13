package com.ecommerce.ShipmentService.service;

import com.ecommerce.ShipmentService.entity.Shipment;
import com.ecommerce.ShipmentService.exceptions.ShipmentCreationException;
import com.ecommerce.ShipmentService.repository.ShipmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    // ✅ Create Shipment
    public Shipment createShipment(Shipment shipment) {
        if (shipment.getAddress() == null || shipment.getAddress().isEmpty()) {
            throw new ShipmentCreationException("Invalid shipment address");
        }
        return shipmentRepository.save(shipment);
    }

    // ✅ Get Shipment by ID
    public Optional<Shipment> getShipmentById(String shipmentId) {
        return shipmentRepository.findById(shipmentId);
    }

    // ✅ Get All Shipments
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    // ✅ Update Shipment Status
    public Shipment updateShipmentStatus(String shipmentId, String status) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found with ID: " + shipmentId));
        shipment.setStatus(status);
        shipment.setUpdatedAt(java.time.LocalDateTime.now());
        return shipmentRepository.save(shipment);
    }

    // ✅ Delete Shipment
    public void deleteShipment(String shipmentId) {
        shipmentRepository.deleteById(shipmentId);
    }

    @Transactional
    public Shipment scheduleShipment(String orderId, String address) {
        if (orderId == null || orderId.isBlank()) {
            throw new ShipmentCreationException("orderId is required");
        }
        if (address == null || address.isBlank()) {
            throw new ShipmentCreationException("Invalid shipment address");
        }

        // Try to find existing shipment for idempotency
        Optional<Shipment> existingOpt = shipmentRepository.findByOrderId(orderId);
        if (existingOpt.isPresent()) {
            Shipment existing = existingOpt.get();
            // If already scheduled or moved forward, just return it
            if (isTerminal(existing.getStatus())) {
                return existing;
            }
            // Otherwise, update its status and timestamps
            existing.setStatus("SCHEDULED");
            existing.setUpdatedAt(LocalDateTime.now());
            return shipmentRepository.save(existing);
        }

        // Create a new shipment
        Shipment shipment = new Shipment();
        shipment.setShipmentId(generateShipmentId());
        shipment.setOrderId(orderId);
        shipment.setAddress(address);
        shipment.setStatus("SCHEDULED");               // advance from PENDING
        shipment.setCreatedAt(LocalDateTime.now());
        shipment.setUpdatedAt(LocalDateTime.now());

        return shipmentRepository.save(shipment);
    }

    private boolean isTerminal(String status) {
        // Adjust based on your lifecycle; treat these as states we don't reschedule
        return "SCHEDULED".equalsIgnoreCase(status)
                || "SHIPPED".equalsIgnoreCase(status)
                || "DELIVERED".equalsIgnoreCase(status)
                || "FAILED".equalsIgnoreCase(status); // You may or may not include FAILED
    }

    private String generateShipmentId() {
        return UUID.randomUUID().toString(); // fits your 64-char column
    }

    // ... your existing methods (createShipment, getShipmentById, getAllShipments, updateShipmentStatus, deleteShipment)


}
