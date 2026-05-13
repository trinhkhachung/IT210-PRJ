package com.example.demoprj.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BookingRequestDTO {
    private Long showtimeId;
    private List<Long> seatIdsList;
}