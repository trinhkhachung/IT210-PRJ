package com.example.demoprj.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class BookingDTO {

    private Long id;
    private String bookingCode;

    private Long userId;
    private String userFullName;

    private Long showtimeId;
    private String movieTitle;
    private String roomName;
    private LocalDateTime startTime;

    private LocalDateTime bookingTime;
    private BigDecimal totalAmount;
    private Integer totalSeats;
    private String status;

    private List<TicketDTO> tickets;
}