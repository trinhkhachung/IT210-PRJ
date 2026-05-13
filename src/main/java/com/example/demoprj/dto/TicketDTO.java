package com.example.demoprj.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketDTO {
    private Long id;
    private Long seatId;
    private String seatNumber;
}