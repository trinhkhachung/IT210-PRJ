package com.example.demoprj.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class AdminBookingDTO {

    private String bookingCode;
    private String userFullName;
    private String movieTitle;
    private String roomName;
    private LocalDateTime bookingTime;
    private BigDecimal totalAmount;
    private Integer totalSeats;
    private String status;
}

