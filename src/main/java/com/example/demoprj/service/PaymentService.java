package com.example.demoprj.service;

import com.example.demoprj.dto.PaymentDTO;
import com.example.demoprj.entity.*;
import com.example.demoprj.repository.BookingRepository;
import com.example.demoprj.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public PaymentDTO initiatePayment(Long bookingId, PaymentMethod method) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking không tồn tại"));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Chỉ có thể thanh toán booking đã xác nhận");
        }

        paymentRepository.findByBookingId(bookingId).ifPresent(p -> paymentRepository.delete(p));

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaymentTime(LocalDateTime.now());
        payment.setTransactionCode("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        return mapToDTO(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentDTO processPayment(Long bookingId, PaymentMethod method) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin thanh toán"));

        try {
            switch (method) {
                case CARD:
                    processCardPayment(payment);
                    break;
                case WALLET:
                    processWalletPayment(payment);
                    break;
                case CASH:
                    processCashPayment(payment);
                    break;
                default:
                    throw new RuntimeException("Phương thức thanh toán không hỗ trợ");
            }

            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setNotes("Thanh toán thành công qua " + method.getDisplayName());

            Booking booking = payment.getBooking();
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);

            return mapToDTO(paymentRepository.save(payment));

        } catch (Exception e) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setNotes("Lỗi: " + e.getMessage());
            paymentRepository.save(payment);
            throw e;
        }
    }

    private void processCardPayment(Payment payment) {
        if (payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền không hợp lệ");
        }
    }

    private void processWalletPayment(Payment payment) {
        if (payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền không hợp lệ");
        }
    }

    private void processCashPayment(Payment payment) {
        // Tiền mặt - xác nhận luôn
    }

    @Transactional(readOnly = true)
    public PaymentDTO getPaymentByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin thanh toán"));
        return mapToDTO(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentDTO> getUserPayments(Long userId) {
        return paymentRepository.findByBooking_UserId(userId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private PaymentDTO mapToDTO(Payment payment) {
        PaymentDTO dto = new PaymentDTO();
        dto.setId(payment.getId());
        dto.setBookingId(payment.getBooking().getId());
        dto.setBookingCode(payment.getBooking().getBookingCode());
        dto.setMovieTitle(payment.getBooking().getShowtime().getMovie().getTitle());
        dto.setRoomName(payment.getBooking().getShowtime().getRoom().getName());
        dto.setTotalSeats(payment.getBooking().getTotalSeats());
        dto.setAmount(payment.getAmount());
        dto.setMethod(payment.getMethod() != null ? payment.getMethod().getDisplayName() : "N/A");
        dto.setStatus(payment.getStatus().getDisplayName());
        dto.setPaymentTime(payment.getPaymentTime());
        dto.setTransactionCode(payment.getTransactionCode());
        dto.setNotes(payment.getNotes());
        dto.setUserFullName(payment.getBooking().getUser().getFullName());
        dto.setUserEmail(payment.getBooking().getUser().getEmail());
        return dto;
    }
}

