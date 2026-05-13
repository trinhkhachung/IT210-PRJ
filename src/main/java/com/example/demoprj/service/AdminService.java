package com.example.demoprj.service;

import com.example.demoprj.dto.AdminBookingDTO;
import com.example.demoprj.dto.AdminDashboardDTO;
import com.example.demoprj.dto.AdminUserDTO;
import com.example.demoprj.entity.Booking;
import com.example.demoprj.entity.BookingStatus;
import com.example.demoprj.entity.Role;
import com.example.demoprj.entity.ShowtimeStatus;
import com.example.demoprj.entity.User;
import com.example.demoprj.repository.BookingRepository;
import com.example.demoprj.repository.MovieRepository;
import com.example.demoprj.repository.RoomRepository;
import com.example.demoprj.repository.ShowtimeRepository;
import com.example.demoprj.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;

    public AdminService(UserRepository userRepository,
                        BookingRepository bookingRepository,
                        MovieRepository movieRepository,
                        RoomRepository roomRepository,
                        ShowtimeRepository showtimeRepository) {
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
        this.showtimeRepository = showtimeRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDTO getDashboard() {
        AdminDashboardDTO dto = new AdminDashboardDTO();

        dto.setTotalUsers(userRepository.count());
        dto.setAdminUsers(userRepository.countByRole(Role.ADMIN));
        dto.setStaffUsers(userRepository.countByRole(Role.STAFF));
        dto.setCustomerUsers(userRepository.countByRole(Role.CUSTOMER));

        dto.setTotalMovies(movieRepository.count());
        dto.setTotalRooms(roomRepository.count());
        dto.setTotalShowtimes(showtimeRepository.count());
        dto.setAvailableShowtimes(showtimeRepository.countByStatus(ShowtimeStatus.AVAILABLE));
        dto.setSoldOutShowtimes(showtimeRepository.countByStatus(ShowtimeStatus.SOLD_OUT));
        dto.setExpiredShowtimes(showtimeRepository.countByStatus(ShowtimeStatus.EXPIRED));

        dto.setTotalBookings(bookingRepository.count());
        dto.setConfirmedBookings(bookingRepository.countByStatus(BookingStatus.CONFIRMED));
        dto.setPendingBookings(bookingRepository.countByStatus(BookingStatus.PENDING));
        dto.setCancelledBookings(bookingRepository.countByStatus(BookingStatus.CANCELLED));
        dto.setTotalRevenue(bookingRepository.sumTotalAmountByStatus(BookingStatus.CONFIRMED));

        dto.setRecentUsers(mapUsers(userRepository.findTop5ByOrderByCreatedAtDesc()));
        dto.setRecentBookings(mapBookings(bookingRepository.findTop5ByOrderByBookingTimeDesc()));

        return dto;
    }

    @Transactional(readOnly = true)
    public List<AdminUserDTO> getUsers(Role role) {
        List<User> users = role == null
                ? userRepository.findAllByOrderByCreatedAtDesc()
                : userRepository.findByRoleOrderByCreatedAtDesc(role);

        return mapUsers(users);
    }

    @Transactional
    public void updateUserRole(Long userId, Role role, Long currentUserId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));

        if (Objects.equals(user.getId(), currentUserId) && role != Role.ADMIN) {
            throw new RuntimeException("Không thể tự hạ quyền của chính mình");
        }

        if (user.getRole() == Role.ADMIN && role != Role.ADMIN && userRepository.countByRole(Role.ADMIN) <= 1) {
            throw new RuntimeException("Phải còn ít nhất một tài khoản quản trị");
        }

        user.setRole(role);
        userRepository.save(user);
    }

    private List<AdminUserDTO> mapUsers(List<User> users) {
        return users.stream()
                .map(user -> {
                    AdminUserDTO dto = new AdminUserDTO();
                    dto.setId(user.getId());
                    dto.setUsername(user.getUsername());
                    dto.setFullName(user.getFullName());
                    dto.setEmail(user.getEmail());
                    dto.setPhone(user.getPhone());
                    dto.setRole(user.getRole().name());
                    dto.setCreatedAt(user.getCreatedAt());
                    dto.setBookingCount(bookingRepository.countByUserId(user.getId()));
                    return dto;
                })
                .toList();
    }

    private List<AdminBookingDTO> mapBookings(List<Booking> bookings) {
        return bookings.stream()
                .map(booking -> {
                    AdminBookingDTO dto = new AdminBookingDTO();
                    dto.setBookingCode(booking.getBookingCode());
                    dto.setUserFullName(booking.getUser().getFullName());
                    dto.setMovieTitle(booking.getShowtime().getMovie().getTitle());
                    dto.setRoomName(booking.getShowtime().getRoom().getName());
                    dto.setBookingTime(booking.getBookingTime());
                    dto.setTotalAmount(booking.getTotalAmount());
                    dto.setTotalSeats(booking.getTotalSeats());
                    dto.setStatus(booking.getStatus().name());
                    return dto;
                })
                .toList();
    }
}

