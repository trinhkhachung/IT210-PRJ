package com.example.demoprj.config;

import com.example.demoprj.entity.*;
import com.example.demoprj.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final GenreRepository genreRepository;
    private final RoomRepository roomRepository;
    private final SeatRepository seatRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           GenreRepository genreRepository,
                           RoomRepository roomRepository,
                           SeatRepository seatRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.genreRepository = genreRepository;
        this.roomRepository = roomRepository;
        this.seatRepository = seatRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initializeUsers();
        initializeGenres();
        initializeRoomsAndSeats();
    }

    private void initializeUsers() {
        if (userRepository.count() == 0) {
            // Admin
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@cinema.com");
            admin.setFullName("Administrator");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);

            // Staff
            User staff = new User();
            staff.setUsername("staff");
            staff.setPassword(passwordEncoder.encode("123456"));
            staff.setEmail("staff@cinema.com");
            staff.setFullName("Nhân viên rạp");
            staff.setRole(Role.STAFF);
            userRepository.save(staff);

            // Customer
            User customer = new User();
            customer.setUsername("customer");
            customer.setPassword(passwordEncoder.encode("123456"));
            customer.setEmail("customer@gmail.com");
            customer.setFullName("Khách hàng");
            customer.setRole(Role.CUSTOMER);
            userRepository.save(customer);

            System.out.println("✅ Đã tạo tài khoản mẫu: admin/123456, staff/123456, customer/123456");
        }
    }

    private void initializeGenres() {
        if (genreRepository.count() == 0) {
            String[] genreNames = {"Hành Động", "Kinh Dị", "Tình Cảm", "Khoa Học Viễn Tưởng", "Hoạt Hình", "Tâm Lý"};
            for (String name : genreNames) {
                Genre genre = new Genre();
                genre.setName(name);
                genreRepository.save(genre);
            }
            System.out.println("✅ Đã tạo thể loại phim");
        }
    }

    private void initializeRoomsAndSeats() {
        if (roomRepository.count() == 0) {
            createRoomWithSeats("Phòng 1", 40);
            createRoomWithSeats("Phòng 2", 50);
            createRoomWithSeats("Phòng 3", 35);
            System.out.println("✅ Đã tạo phòng chiếu và ghế ngồi");
        }
    }

    private void createRoomWithSeats(String roomName, int capacity) {
        Room room = new Room();
        room.setName(roomName);
        room.setCapacity(capacity);
        room = roomRepository.save(room);

        List<Seat> seats = new ArrayList<>();
        char row = 'A';
        int seatsPerRow = 10;

        for (int i = 1; i <= capacity; i++) {
            Seat seat = new Seat();
            seat.setRoom(room);
            seat.setSeatNumber(row + String.valueOf((i - 1) % seatsPerRow + 1));
            seats.add(seat);

            if (i % seatsPerRow == 0) {
                row++;
            }
        }
        seatRepository.saveAll(seats);
    }
}