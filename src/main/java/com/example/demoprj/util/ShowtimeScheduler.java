package com.example.demoprj.util;

import com.example.demoprj.entity.Showtime;
import com.example.demoprj.entity.ShowtimeStatus;
import com.example.demoprj.entity.BookingStatus;
import com.example.demoprj.repository.ShowtimeRepository;
import com.example.demoprj.repository.TicketRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Tự động cập nhật trạng thái suất chiếu
 */
@Component
public class ShowtimeScheduler {

    private final ShowtimeRepository showtimeRepository;
    private final TicketRepository ticketRepository;

    public ShowtimeScheduler(
            ShowtimeRepository showtimeRepository,
            TicketRepository ticketRepository
    ) {
        this.showtimeRepository = showtimeRepository;
        this.ticketRepository = ticketRepository;
    }

    /**
     * Chạy mỗi 5 phút để cập nhật trạng thái suất chiếu
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes
    @Transactional
    public void updateShowtimeStatus() {
        LocalDateTime now = LocalDateTime.now();

        // Lấy tất cả suất chiếu còn AVAILABLE
        List<Showtime> availableShowtimes = showtimeRepository
                .findByStatus(ShowtimeStatus.AVAILABLE);

        for (Showtime showtime : availableShowtimes) {
            // Nếu suất chiếu đã bắt đầu hoặc kết thúc -> EXPIRED
            if (showtime.getEndTime().isBefore(now)) {
                showtime.setStatus(ShowtimeStatus.EXPIRED);
                showtimeRepository.save(showtime);
                System.out.println("✓ Showtime #" + showtime.getId() + " marked as EXPIRED");
            }
            // Nếu suất chiếu sắp bắt đầu, kiểm tra xem hết vé chưa
            else if (showtime.getStartTime().isBefore(now.plusHours(24))) {
                checkAndUpdateSoldOut(showtime);
            }
        }

        // Cập nhật suất chiếu SOLD_OUT thành EXPIRED nếu đã kết thúc
        List<Showtime> soldOutShowtimes = showtimeRepository
                .findByStatus(ShowtimeStatus.SOLD_OUT);

        for (Showtime showtime : soldOutShowtimes) {
            if (showtime.getEndTime().isBefore(now)) {
                showtime.setStatus(ShowtimeStatus.EXPIRED);
                showtimeRepository.save(showtime);
                System.out.println("✓ Sold-out Showtime #" + showtime.getId() + " marked as EXPIRED");
            }
        }
    }

    /**
     * Kiểm tra và cập nhật trạng thái SOLD_OUT
     */
    private void checkAndUpdateSoldOut(Showtime showtime) {
        // Đếm số vé đã bán
        long ticketCount = ticketRepository.countByShowtimeIdAndBooking_Status(
                showtime.getId(),
                BookingStatus.CONFIRMED);

        // Đếm tổng số ghế
        long totalSeats = showtime.getRoom().getSeats().size();

        // Nếu hết vé -> SOLD_OUT
        if (ticketCount >= totalSeats) {
            showtime.setStatus(ShowtimeStatus.SOLD_OUT);
            showtimeRepository.save(showtime);
            System.out.println("✓ Showtime #" + showtime.getId() + " marked as SOLD_OUT");
        }
    }
}

