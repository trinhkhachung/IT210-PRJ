package com.example.demoprj.repository;

import com.example.demoprj.entity.Payment;
import com.example.demoprj.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByBookingId(Long bookingId);

    List<Payment> findByStatus(PaymentStatus status);

    List<Payment> findByBooking_UserId(Long userId);

    long countByStatus(PaymentStatus status);
}

