package com.example.demoprj.repository;

import com.example.demoprj.entity.Booking;
import com.example.demoprj.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Booking theo user
     */
    List<Booking> findByUserId(Long userId);

    /**
     * Booking theo status
     */
    List<Booking> findByStatus(BookingStatus status);

    /**
     * Booking theo showtime
     */
    List<Booking> findByShowtimeId(Long showtimeId);

    /**
     * Booking mới nhất
     */
    List<Booking> findAllByOrderByBookingTimeDesc();

    /**
     * Booking theo khoảng thời gian
     */
    List<Booking> findByBookingTimeBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    /**
     * Đếm booking theo user
     */
    long countByUserId(Long userId);

    /**
     * Đếm booking theo showtime
     */
    long countByShowtimeId(Long showtimeId);

    long countByStatus(BookingStatus status);

    List<Booking> findTop5ByOrderByBookingTimeDesc();

    @Query("""
        SELECT COALESCE(SUM(b.totalAmount), 0)
        FROM Booking b
        WHERE b.status = :status
    """)
    BigDecimal sumTotalAmountByStatus(@Param("status") BookingStatus status);
}