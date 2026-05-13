package com.example.demoprj.controller;

import com.example.demoprj.entity.BookingStatus;
import com.example.demoprj.entity.Seat;
import com.example.demoprj.repository.SeatRepository;
import com.example.demoprj.repository.TicketRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/booking")
public class BookingApiController {

    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;

    public BookingApiController(SeatRepository seatRepository, TicketRepository ticketRepository) {
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/seats/{showtimeId}/{roomId}")
    public List<SeatAvailabilityDTO> getAvailableSeats(@PathVariable Long showtimeId, @PathVariable Long roomId) {
        // Get all seats in the room
        List<Seat> allSeats = seatRepository.findByRoom_Id(roomId);

        // Get booked seat IDs for this showtime
        List<Long> bookedSeatIds = ticketRepository.findByShowtimeIdAndBooking_Status(
                        showtimeId,
                        BookingStatus.CONFIRMED)
                .stream()
                .map(t -> t.getSeat().getId())
                .toList();

        // Return seat availability
        return allSeats.stream()
                .map(seat -> new SeatAvailabilityDTO(
                        seat.getId(),
                        seat.getSeatNumber(),
                        seat.isAvailable() && !bookedSeatIds.contains(seat.getId())
                ))
                .collect(Collectors.toList());
    }

    public static class SeatAvailabilityDTO {
        public Long id;
        public String seatNumber;
        public boolean available;

        public SeatAvailabilityDTO(Long id, String seatNumber, boolean available) {
            this.id = id;
            this.seatNumber = seatNumber;
            this.available = available;
        }
    }
}
