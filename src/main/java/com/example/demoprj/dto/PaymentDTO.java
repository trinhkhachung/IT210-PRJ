package com.example.demoprj.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PaymentDTO {

    private Long id;
    private Long bookingId;
    private String bookingCode;
    private String movieTitle;
    private String roomName;
    private Integer totalSeats;

    private BigDecimal amount;
    private String method;
    private String status;

    private LocalDateTime paymentTime;
    private String transactionCode;
    private String notes;

    private String userFullName;
    private String userEmail;
}

