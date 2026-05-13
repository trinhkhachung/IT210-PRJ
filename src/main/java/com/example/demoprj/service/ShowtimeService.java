package com.example.demoprj.service;

import com.example.demoprj.dto.ShowtimeDTO;
import com.example.demoprj.entity.Movie;
import com.example.demoprj.entity.Room;
import com.example.demoprj.entity.Showtime;
import com.example.demoprj.entity.ShowtimeStatus;
import com.example.demoprj.repository.MovieRepository;
import com.example.demoprj.repository.RoomRepository;
import com.example.demoprj.repository.ShowtimeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;

    public ShowtimeService(
            ShowtimeRepository showtimeRepository,
            MovieRepository movieRepository,
            RoomRepository roomRepository
    ) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
    }

    // =========================
    // GET ALL
    // =========================
    public List<ShowtimeDTO> getAllShowtimes() {
        return showtimeRepository.findAllByOrderByStartTimeAsc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // =========================
    // GET BY ID
    // =========================
    public ShowtimeDTO getShowtimeById(Long id) {
        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Showtime not found"));

        return convertToDTO(showtime);
    }

    // =========================
    // CREATE
    // =========================
    @Transactional
    public void createShowtime(ShowtimeDTO dto) {

        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        Showtime showtime = new Showtime();

        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setStartTime(dto.getStartTime());
        showtime.setStatus(ShowtimeStatus.AVAILABLE);

        // end time
        LocalDateTime endTime =
                dto.getStartTime()
                        .plusMinutes(movie.getDuration())
                        .plusMinutes(15);

        showtime.setEndTime(endTime);

        // conflict check
        List<Showtime> conflicts =
                showtimeRepository.findConflictingShowtimes(
                        room.getId(),
                        dto.getStartTime(),
                        endTime
                );

        if (!conflicts.isEmpty()) {
            throw new RuntimeException(
                    "Phòng đã có suất chiếu khác!"
            );
        }

        showtimeRepository.save(showtime);
    }

    // =========================
    // UPDATE
    // =========================
    @Transactional
    public void updateShowtime(Long id, ShowtimeDTO dto) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Showtime not found"));

        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() ->
                        new RuntimeException("Movie not found"));

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() ->
                        new RuntimeException("Room not found"));

        showtime.setMovie(movie);
        showtime.setRoom(room);
        showtime.setStartTime(dto.getStartTime());

        LocalDateTime endTime =
                dto.getStartTime()
                        .plusMinutes(movie.getDuration())
                        .plusMinutes(15);

        showtime.setEndTime(endTime);

        List<Showtime> conflicts =
                showtimeRepository.findConflictingShowtimes(
                                room.getId(),
                                dto.getStartTime(),
                                endTime
                        )
                        .stream()
                        .filter(s -> !s.getId().equals(id))
                        .toList();

        if (!conflicts.isEmpty()) {
            throw new RuntimeException(
                    "Phòng đã có suất chiếu khác!"
            );
        }

        showtimeRepository.save(showtime);
    }

    // =========================
    // DELETE
    // =========================
    @Transactional
    public void deleteShowtime(Long id) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Showtime not found"));

        showtimeRepository.delete(showtime);
    }

    // =========================
    // AVAILABLE
    // =========================
    public List<ShowtimeDTO> getAvailableShowtimes() {

        return showtimeRepository
                .findByStatusAndStartTimeAfter(
                        ShowtimeStatus.AVAILABLE,
                        LocalDateTime.now()
                )
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public List<Showtime> getAvailableShowtimesByMovie(Long movieId) {

        return showtimeRepository.findAll()
                .stream()
                .filter(s ->
                        s.getMovie().getId().equals(movieId)
                                &&
                                s.getStatus() == ShowtimeStatus.AVAILABLE
                                &&
                                s.getStartTime().isAfter(LocalDateTime.now())
                )
                .toList();
    }

    public List<Showtime> getVisibleShowtimesByMovie(Long movieId) {

        return showtimeRepository.findAll()
                .stream()
                .filter(s ->
                        s.getMovie().getId().equals(movieId)
                                && s.getStartTime().isAfter(LocalDateTime.now())
                                && s.getStatus() != ShowtimeStatus.EXPIRED
                )
                .toList();
    }
    // =========================
    // DTO
    // =========================
    private ShowtimeDTO convertToDTO(Showtime showtime) {

        ShowtimeDTO dto = new ShowtimeDTO();

        dto.setId(showtime.getId());

        dto.setMovieId(showtime.getMovie().getId());
        dto.setMovieTitle(showtime.getMovie().getTitle());

        dto.setRoomId(showtime.getRoom().getId());
        dto.setRoomName(showtime.getRoom().getName());

        dto.setStartTime(showtime.getStartTime());
        dto.setEndTime(showtime.getEndTime());

        dto.setStatus(showtime.getStatus().name());

        return dto;
    }
}