package com.example.demoprj.service;

import com.example.demoprj.entity.Room;
import com.example.demoprj.entity.Seat;
import com.example.demoprj.repository.ShowtimeRepository;
import com.example.demoprj.repository.RoomRepository;
import com.example.demoprj.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final SeatRepository seatRepository;
    private final ShowtimeRepository showtimeRepository;

    public RoomService(RoomRepository roomRepository,
                       SeatRepository seatRepository,
                       ShowtimeRepository showtimeRepository) {
        this.roomRepository = roomRepository;
        this.seatRepository = seatRepository;
        this.showtimeRepository = showtimeRepository;
    }

    // =========================
    // GET ALL ROOMS
    // =========================
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // =========================
    // GET ROOM BY ID
    // =========================
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room not found"));
    }

    // =========================
    // CREATE ROOM + AUTO SEATS
    // =========================
    @Transactional
    public void createRoom(Room room) {

        if (room.getName() == null || room.getName().trim().isEmpty()) {
            throw new RuntimeException("Tên phòng không được để trống");
        }

        // FIX: không phụ thuộc user input capacity
        room.setCapacity(50);

        Room savedRoom = roomRepository.save(room);

        List<Seat> seats = createSeatsForRoom(savedRoom);

        savedRoom.setSeats(seats);

    }

    // =========================
    // UPDATE ROOM
    // =========================
    @Transactional
    public void updateRoom(Long id, Room roomData) {

        Room room = getRoomById(id);

        if (roomData.getName() != null && !roomData.getName().trim().isEmpty()) {
            room.setName(roomData.getName());
        }

        roomRepository.save(room);
    }

    // =========================
    // DELETE ROOM SAFELY
    // =========================
    @Transactional
    public void deleteRoom(Long id) {

        Room room = getRoomById(id);

        if (!showtimeRepository.findByRoomId(room.getId()).isEmpty()) {
            throw new RuntimeException("Không thể xóa phòng đã có suất chiếu");
        }

        List<Seat> seats = seatRepository.findByRoom_Id(room.getId());
        seatRepository.deleteAll(seats);

        roomRepository.delete(room);
    }

    // =========================
    // CREATE SEATS FOR ROOM
    // =========================
    private List<Seat> createSeatsForRoom(Room room) {

        List<Seat> seats = new ArrayList<>();

        int rows = 5;   // A -> E
        int cols = 10;  // 1 -> 10

        for (int r = 0; r < rows; r++) {

            char rowLetter = (char) ('A' + r);

            for (int c = 1; c <= cols; c++) {

                Seat seat = new Seat();
                seat.setRoom(room);
                seat.setSeatNumber(rowLetter + String.valueOf(c));
                seat.setAvailable(true);

                seats.add(seat);
            }
        }

        return seatRepository.saveAll(seats);
    }
}