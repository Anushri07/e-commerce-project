package com.ecommerce.ShipmentService.repository;

import com.ecommerce.ShipmentService.entity.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, String> {
    Optional<Shipment> findByOrderId(String orderId);
// You can add custom query methods if needed, for example:
// List<Shipment> findByStatus(String status);
// Optional<Shipment> findByOrderId(String orderId);
}