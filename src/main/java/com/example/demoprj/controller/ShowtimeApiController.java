package com.example.demoprj.controller;

import com.example.demoprj.dto.ShowtimeDTO;
import com.example.demoprj.entity.ShowtimeStatus;
import com.example.demoprj.service.ShowtimeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/showtimes")
public class ShowtimeApiController {

    private final ShowtimeService showtimeService;

    public ShowtimeApiController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    @GetMapping
    public List<ShowtimeDTO> getAllShowtimes() {
        return showtimeService.getAllShowtimes().stream()
                .filter(s -> !s.getStatus().equals(ShowtimeStatus.EXPIRED.name()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ShowtimeDTO getShowtime(@PathVariable Long id) {
        return showtimeService.getShowtimeById(id);
    }
}
