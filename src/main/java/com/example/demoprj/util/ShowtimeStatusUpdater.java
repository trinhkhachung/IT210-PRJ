package com.example.demoprj.util;

import com.example.demoprj.entity.BookingStatus;
import com.example.demoprj.entity.ShowtimeStatus;
import com.example.demoprj.entity.Showtime;
import com.example.demoprj.repository.ShowtimeRepository;
import com.example.demoprj.repository.TicketRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ShowtimeStatusUpdater {

    private final ShowtimeRepository showtimeRepository;
    private final TicketRepository ticketRepository;

    public ShowtimeStatusUpdater(ShowtimeRepository showtimeRepository, TicketRepository ticketRepository) {
        this.showtimeRepository = showtimeRepository;
        this.ticketRepository = ticketRepository;
    }

    @Scheduled(fixedDelay = 60000) // Run every 1 minute
    @Transactional
    public void updateShowtimeStatuses() {
        List<Showtime> showtimes = showtimeRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        for (Showtime showtime : showtimes) {
            // Mark as expired if past start time
            if (showtime.getStartTime().isBefore(now) && showtime.getStatus() != ShowtimeStatus.EXPIRED) {
                showtime.setStatus(ShowtimeStatus.EXPIRED);
                showtimeRepository.save(showtime);
            }

            // Mark as sold out if all seats are booked
            long bookedSeats = ticketRepository.countByShowtimeIdAndBooking_Status(
                    showtime.getId(),
                    BookingStatus.CONFIRMED);
            if (bookedSeats >= showtime.getRoom().getCapacity() && showtime.getStatus() == ShowtimeStatus.AVAILABLE) {
                showtime.setStatus(ShowtimeStatus.SOLD_OUT);
                showtimeRepository.save(showtime);
            }
        }
    }
}
