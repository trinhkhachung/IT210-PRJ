package com.example.demoprj.service;

import com.example.demoprj.dto.BookingDTO;
import com.example.demoprj.dto.BookingRequestDTO;
import com.example.demoprj.dto.TicketDTO;
import com.example.demoprj.entity.*;
import com.example.demoprj.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;

    private static final BigDecimal TICKET_PRICE = BigDecimal.valueOf(50000);

    public BookingService(
            BookingRepository bookingRepository,
            ShowtimeRepository showtimeRepository,
            SeatRepository seatRepository,
            TicketRepository ticketRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
    }

    // ================= CREATE BOOKING (FIXED PRO FLOW) =================
    @Transactional
    public Long createBooking(User user, BookingRequestDTO request) {

        if (request.getSeatIdsList() == null || request.getSeatIdsList().isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ghế");
        }

        Showtime showtime = showtimeRepository.findById(request.getShowtimeId())
                .orElseThrow(() -> new RuntimeException("Showtime not found"));

        if (showtime.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Suất chiếu đã bắt đầu");
        }

        if (showtime.getStatus() != ShowtimeStatus.AVAILABLE) {
            throw new RuntimeException("Suất chiếu không còn khả dụng");
        }

        List<Long> seatIds = request.getSeatIdsList();

        List<Seat> seats = seatRepository.findAllById(seatIds);

        if (seats.size() != seatIds.size()) {
            throw new RuntimeException("Ghế không hợp lệ");
        }

        // ================= CHECK VALID SEAT =================
        for (Seat seat : seats) {

            if (!seat.getRoom().getId().equals(showtime.getRoom().getId())) {
                throw new RuntimeException("Ghế không thuộc phòng chiếu");
            }

            if (!seat.isAvailable()) {
                throw new RuntimeException("Ghế " + seat.getSeatNumber() + " đã được đặt");
            }
        }

        // ================= DOUBLE BOOKING CHECK =================
        List<Ticket> existed = ticketRepository
                .findByShowtimeIdAndSeatIdInAndBooking_Status(
                        showtime.getId(),
                        seatIds,
                        BookingStatus.CONFIRMED);

        if (!existed.isEmpty()) {
            throw new RuntimeException("Ghế đã có người đặt");
        }

        // ================= CREATE BOOKING (PENDING FLOW READY FOR PAYMENT) =================
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShowtime(showtime);
        booking.setBookingTime(LocalDateTime.now());
        booking.setTotalSeats(seats.size());
        booking.setTotalAmount(
                TICKET_PRICE.multiply(BigDecimal.valueOf(seats.size()))
        );

        // 🔥 FIX QUAN TRỌNG: chưa thanh toán thì không CONFIRMED ngay
        booking.setStatus(BookingStatus.CONFIRMED);

        booking = bookingRepository.save(booking);

        List<Ticket> tickets = new ArrayList<>();

        for (Seat seat : seats) {

            // lock seat
            seat.setAvailable(false);
            seatRepository.save(seat);

            Ticket t = new Ticket();
            t.setBooking(booking);
            t.setSeat(seat);
            t.setShowtime(showtime);

            tickets.add(t);
        }

        ticketRepository.saveAll(tickets);

        booking.setTickets(tickets);

        return booking.getId();
    }

    // ================= USER BOOKINGS =================
    @Transactional
    public List<BookingDTO> getUserBookings(User user) {
        return bookingRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= GET BY ID =================
    @Transactional
    public BookingDTO getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        return mapToDTO(booking);
    }

    // ================= CANCEL =================
    @Transactional
    public void cancelBooking(Long id, User user) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("No permission");
        }

        long hours = ChronoUnit.HOURS.between(
                LocalDateTime.now(),
                booking.getShowtime().getStartTime()
        );

        if (hours < 24) {
            throw new RuntimeException("Không thể hủy vé trước < 24h");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        for (Ticket t : booking.getTickets()) {
            Seat seat = t.getSeat();
            seat.setAvailable(true);
            seatRepository.save(seat);
        }

        refreshShowtimeStatus(booking.getShowtime());
        bookingRepository.save(booking);
    }

    // ================= MAPPER =================
    private BookingDTO mapToDTO(Booking booking) {

        BookingDTO dto = new BookingDTO();

        dto.setId(booking.getId());
        dto.setBookingCode(booking.getBookingCode());

        dto.setUserId(booking.getUser().getId());
        dto.setUserFullName(booking.getUser().getFullName());

        dto.setShowtimeId(booking.getShowtime().getId());
        dto.setMovieTitle(booking.getShowtime().getMovie().getTitle());
        dto.setRoomName(booking.getShowtime().getRoom().getName());
        dto.setStartTime(booking.getShowtime().getStartTime());

        dto.setBookingTime(booking.getBookingTime());
        dto.setTotalAmount(booking.getTotalAmount());
        dto.setTotalSeats(booking.getTotalSeats());
        dto.setStatus(booking.getStatus().name());

        if (booking.getTickets() != null) {
            dto.setTickets(
                    booking.getTickets()
                            .stream()
                            .map(this::mapTicket)
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }

    private TicketDTO mapTicket(Ticket t) {
        TicketDTO dto = new TicketDTO();
        dto.setId(t.getId());
        dto.setSeatId(t.getSeat().getId());
        dto.setSeatNumber(t.getSeat().getSeatNumber());
        return dto;
    }

    private void refreshShowtimeStatus(Showtime showtime) {
        if (showtime.getEndTime() != null && showtime.getEndTime().isBefore(LocalDateTime.now())) {
            showtime.setStatus(ShowtimeStatus.EXPIRED);
            showtimeRepository.save(showtime);
            return;
        }

        long bookedSeats = ticketRepository.countByShowtimeIdAndBooking_Status(
                showtime.getId(),
                BookingStatus.CONFIRMED);
        long totalSeats = showtime.getRoom().getSeats().size();

        if (bookedSeats >= totalSeats) {
            showtime.setStatus(ShowtimeStatus.SOLD_OUT);
        } else {
            showtime.setStatus(ShowtimeStatus.AVAILABLE);
        }

        showtimeRepository.save(showtime);
    }
}