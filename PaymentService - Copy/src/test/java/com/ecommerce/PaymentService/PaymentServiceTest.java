package com.ecommerce.PaymentService;


import com.ecommerce.PaymentService.entity.Payment;
import com.ecommerce.PaymentService.exceptions.PaymentException;
import com.ecommerce.PaymentService.repository.PaymentRepository;
import com.ecommerce.PaymentService.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreatePayment() {
        Payment payment = new Payment();
        payment.setPaymentId("PAY123");

        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        Payment result = paymentService.createPayment(payment);
        assertNotNull(result);
        assertEquals("PAY123", result.getPaymentId());
        verify(paymentRepository, times(1)).save(payment);
    }

    @Test
    void testUpdatePaymentStatus_Success() {
        Payment payment = new Payment();
        payment.setPaymentId("PAY123");
        payment.setStatus("PENDING");

        when(paymentRepository.findById("PAY123")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        Payment updated = paymentService.updatePaymentStatus("PAY123", "SUCCESS");
        assertEquals("SUCCESS", updated.getStatus());
    }

    @Test
    void testUpdatePaymentStatus_InvalidStatus() {
        Payment payment = new Payment();
        payment.setPaymentId("PAY123");

        when(paymentRepository.findById("PAY123")).thenReturn(Optional.of(payment));

        PaymentException ex = assertThrows(PaymentException.class,
                () -> paymentService.updatePaymentStatus("PAY123", "INVALID"));
        assertEquals(400, ex.getCode());
    }

    @Test
    void testDeletePayment_NotFound() {
        when(paymentRepository.existsById("PAY123")).thenReturn(false);

        PaymentException ex = assertThrows(PaymentException.class,
                () -> paymentService.deletePayment("PAY123"));
        assertEquals(404, ex.getCode());
    }
}

