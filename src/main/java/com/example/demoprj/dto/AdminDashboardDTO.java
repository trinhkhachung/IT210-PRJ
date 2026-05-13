package com.example.demoprj.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class AdminDashboardDTO {

    private long totalUsers;
    private long adminUsers;
    private long staffUsers;
    private long customerUsers;

    private long totalMovies;
    private long totalRooms;
    private long totalShowtimes;
    private long availableShowtimes;
    private long soldOutShowtimes;
    private long expiredShowtimes;

    private long totalBookings;
    private long confirmedBookings;
    private long pendingBookings;
    private long cancelledBookings;

    private BigDecimal totalRevenue = BigDecimal.ZERO;

    private List<AdminUserDTO> recentUsers = new ArrayList<>();
    private List<AdminBookingDTO> recentBookings = new ArrayList<>();
}

