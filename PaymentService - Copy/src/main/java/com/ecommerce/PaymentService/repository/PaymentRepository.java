package com.ecommerce.PaymentService.repository;


import com.ecommerce.PaymentService.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    // You can add custom query methods here if needed
    Optional<Payment> findByOrderId(String orderId);
    // Example:
    // List<Payment> findByStatus(String status);
    // List<Payment> findByOrderId(String orderId);
}

