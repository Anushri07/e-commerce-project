package com.ecommerce.PaymentService.service;

import com.ecommerce.PaymentService.entity.Payment;
import com.ecommerce.PaymentService.exceptions.PaymentException;
import com.ecommerce.PaymentService.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Create a new payment
    public Payment createPayment(Payment payment) {
        payment.setCreatedAt(Timestamp.valueOf(LocalDateTime.now())); // Auto timestamp
        return paymentRepository.save(payment);
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    // Get payment by ID
    public Optional<Payment> getPaymentById(String paymentId) {
        return paymentRepository.findById(paymentId);
    }

    // Update payment status
    public Payment updatePaymentStatus(String paymentId, String status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentException("Payment not found for ID: " + paymentId, 404));

        // Validate status
        List<String> validStatuses = List.of("PENDING", "SUCCESS", "FAILED");
        if (!validStatuses.contains(status.toUpperCase())) {
            throw new PaymentException("Invalid status value: " + status, 400);
        }

        payment.setStatus(status.toUpperCase());
        return paymentRepository.save(payment);
    }

    // Delete payment
    public void deletePayment(String paymentId) {
        if (!paymentRepository.existsById(paymentId)) {
            throw new PaymentException("Payment not found for ID: " + paymentId, 404);
        }
        paymentRepository.deleteById(paymentId);
    }



    @Transactional
    public Payment processPayment(String orderId, double amount) {
        if (orderId == null || orderId.isBlank()) {
            throw new PaymentException("orderId is required", 400);
        }
        if (amount <= 0) {
            throw new PaymentException("amount must be positive", 400);
        }

        // Check if a payment already exists for this order (idempotency)
        Optional<Payment> existingOpt = paymentRepository.findByOrderId(orderId);
        if (existingOpt.isPresent()) {
            Payment existing = existingOpt.get();
            if ("SUCCESS".equalsIgnoreCase(existing.getStatus())) {
                // Already paid successfully; return as-is
                return existing;
            }
            // If PENDING/FAILED, we (re)attempt charge below using the same record
        }

        Payment payment = existingOpt.orElseGet(() -> {
            Payment p = new Payment();
            p.setPaymentId(generatePaymentId());
            p.setOrderId(orderId);
            p.setAmount(amount);
            p.setCurrency("INR");           // default as per entity
            p.setStatus("PENDING");         // default as per entity
            p.setPaymentMethod("UPI");      // example; set from event or config if needed
            p.setCreatedAt(nowTs());
            return paymentRepository.save(p);
        });

        // Simulate a gateway charge (replace with actual provider integration)
        boolean charged = simulateCharge(amount);

        // Update status and timestamp
        payment.setStatus(charged ? "SUCCESS" : "FAILED");
        // If you add updatedAt in the entity, set it here; for now we reuse createdAt or keep a separate field
        // payment.setUpdatedAt(nowTs()); // if the field exists
        payment = paymentRepository.save(payment);

        System.out.println("✅ Payment " + payment.getStatus() + " for order " + orderId);
        return payment;
    }

    /**
     * Compensation already present in your code:
     * - Finds payment by orderId and marks as REFUNDED.
     */
    @Transactional
    public void refundPayment(String orderId) {
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(orderId);
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            payment.setStatus("REFUNDED");
            // payment.setUpdatedAt(nowTs()); // if you add an updatedAt field
            paymentRepository.save(payment);
            System.out.println("✅ Payment refunded for order " + orderId);
        } else {
            System.out.println("⚠ No payment found for order " + orderId + ". Skipping refund.");
        }
    }

    // --- Helpers ---

    private String generatePaymentId() {
        // Keep it within 64 chars as per column constraint; UUID fits
        return UUID.randomUUID().toString();
    }

    private Timestamp nowTs() {
        return Timestamp.valueOf(LocalDateTime.now());
    }

    private boolean simulateCharge(double amount) {
        // Demo rule: approve any positive amount.
        // Replace with a call to your PSP (Razorpay/Stripe/etc.) and handle their response codes/webhooks.
        return amount > 0;
    }



}