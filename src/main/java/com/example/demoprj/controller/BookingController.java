package com.example.demoprj.controller;

import com.example.demoprj.dto.BookingRequestDTO;
import com.example.demoprj.entity.BookingStatus;
import com.example.demoprj.entity.Seat;
import com.example.demoprj.entity.Showtime;
import com.example.demoprj.entity.ShowtimeStatus;
import com.example.demoprj.entity.User;
import com.example.demoprj.repository.SeatRepository;
import com.example.demoprj.repository.ShowtimeRepository;
import com.example.demoprj.repository.TicketRepository;
import com.example.demoprj.service.BookingService;
import com.example.demoprj.service.PaymentService;
import com.example.demoprj.entity.PaymentMethod;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/booking")
@PreAuthorize("hasRole('CUSTOMER')")
public class BookingController {

    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;
    private final TicketRepository ticketRepository;

    public BookingController(BookingService bookingService,
                             PaymentService paymentService,
                             SeatRepository seatRepository,
                             ShowtimeRepository showtimeRepository,
                             TicketRepository ticketRepository) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.seatRepository = seatRepository;
        this.showtimeRepository = showtimeRepository;
        this.ticketRepository = ticketRepository;
    }

    // =========================
    // LIST BOOKING
    // =========================
    @GetMapping
    public String list(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("bookings", bookingService.getUserBookings(user));
        return "booking/list";
    }

    // =========================
    // DETAIL BOOKING
    // =========================
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @AuthenticationPrincipal User user,
                         Model model,
                         RedirectAttributes ra) {
        try {
            var bookingDTO = bookingService.getBookingById(id);

            if (!bookingDTO.getUserId().equals(user.getId())) {
                throw new RuntimeException("No permission to view this booking");
            }

            String showtimeInfo = bookingDTO.getMovieTitle() + " - " +
                    bookingDTO.getRoomName() + " - " +
                    bookingDTO.getStartTime();

            model.addAttribute("booking", bookingDTO);
            model.addAttribute("showtimeInfo", showtimeInfo);

            return "booking/detail";

        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/booking";
        }
    }

    // =========================
    // FORM CHỌN GHẾ
    // =========================
    @GetMapping("/create")
    public String createForm(@RequestParam Long showtimeId,
                             Model model,
                             RedirectAttributes ra) {

        Showtime showtime = showtimeRepository.findById(showtimeId)
                .orElseThrow(() -> new RuntimeException("Showtime not found"));

        if (showtime.getStatus() != ShowtimeStatus.AVAILABLE
                || !showtime.getStartTime().isAfter(LocalDateTime.now())) {
            ra.addFlashAttribute("error", "Suất chiếu không còn khả dụng");
            return "redirect:/home";
        }

        List<Seat> seats = seatRepository.findByRoom_Id(showtime.getRoom().getId());

        long confirmedTickets = ticketRepository.countByShowtimeIdAndBooking_Status(
                showtimeId,
                BookingStatus.CONFIRMED);

        if (confirmedTickets >= seats.size()) {
            showtime.setStatus(ShowtimeStatus.SOLD_OUT);
            showtimeRepository.save(showtime);
            ra.addFlashAttribute("error", "Suất chiếu đã hết vé");
            return "redirect:/home";
        }

        List<Long> bookedSeatIds = ticketRepository.findByShowtimeIdAndBooking_Status(
                        showtimeId,
                        BookingStatus.CONFIRMED)
                .stream()
                .map(t -> t.getSeat().getId())
                .toList();

        // Ghế theo thứ tự ID (trùng thứ tự seed A1→E10) — UI PHẢI gửi đúng seat.id từ DB,
        // không dùng chỉ số 1..N (lỗi phòng 2/3: id 51+ nhưng form gửi 1..50).
        List<Map<String, Object>> seatsForJs = seats.stream()
                .sorted(Comparator.comparing(Seat::getId))
                .map(s -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", s.getId());
                    m.put("seatNumber", s.getSeatNumber());
                    m.put("booked", bookedSeatIds.contains(s.getId()));
                    return m;
                })
                .collect(Collectors.toList());

        model.addAttribute("showtimeId", showtimeId);
        model.addAttribute("seats", seats);
        model.addAttribute("totalSeats", seats.size());
        model.addAttribute("bookedSeats", bookedSeatIds);
        model.addAttribute("seatsData", seatsForJs);

        model.addAttribute("movieTitle", showtime.getMovie().getTitle());
        model.addAttribute("roomName", showtime.getRoom().getName());
        model.addAttribute("showtimeTime", showtime.getStartTime());

        return "booking/create";
    }

    // =========================
    // CREATE BOOKING (FIX CHÍNH)
    // =========================
    @PostMapping("/create")
    public String createBooking(@RequestParam Long showtimeId,
                                @RequestParam(required = false) String seatIds,
                                @AuthenticationPrincipal User user,
                                RedirectAttributes ra) {

        try {

            // 1. CHECK NULL / EMPTY
            if (seatIds == null || seatIds.isBlank()) {
                throw new RuntimeException("Vui lòng chọn ghế");
            }

            // 2. PARSE SAFE
            List<Long> ids = Arrays.stream(seatIds.split(","))
                            .filter(s -> !s.isBlank())
                    .map(Long::parseLong)
                    .collect(Collectors.toList());

            if (ids.isEmpty()) {
                throw new RuntimeException("Vui lòng chọn ít nhất 1 ghế");
            }

            // 3. CREATE REQUEST
            BookingRequestDTO request = new BookingRequestDTO();
            request.setShowtimeId(showtimeId);
            request.setSeatIdsList(ids);

            // 4. CALL SERVICE
            Long bookingId = bookingService.createBooking(user, request);

            paymentService.initiatePayment(bookingId, PaymentMethod.CARD);

            return "redirect:/payment/checkout/" + bookingId;

        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/booking";
        }
    }

    // =========================
    // CANCEL BOOKING
    // =========================
    @PostMapping("/cancel/{id}")
    public String cancel(@PathVariable Long id,
                         @AuthenticationPrincipal User user,
                         RedirectAttributes ra) {

        try {
            bookingService.cancelBooking(id, user);
            ra.addFlashAttribute("success", "Hủy vé thành công");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/booking";
    }
}