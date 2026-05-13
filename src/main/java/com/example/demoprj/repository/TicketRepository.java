package com.example.demoprj.repository;

import com.example.demoprj.entity.BookingStatus;
import com.example.demoprj.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByShowtimeId(Long showtimeId);

    List<Ticket> findByShowtimeIdAndBooking_Status(Long showtimeId, BookingStatus bookingStatus);

    List<Ticket> findByBookingId(Long bookingId);

    List<Ticket> findByShowtimeIdAndSeatIdIn(
            Long showtimeId,
            List<Long> seatIds
    );

    List<Ticket> findByShowtimeIdAndSeatIdInAndBooking_Status(
            Long showtimeId,
            List<Long> seatIds,
            BookingStatus bookingStatus
    );

    long countByShowtimeId(Long showtimeId);

    long countByShowtimeIdAndBooking_Status(Long showtimeId, BookingStatus bookingStatus);
}