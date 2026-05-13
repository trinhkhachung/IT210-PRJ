package com.example.demoprj.service;

import com.example.demoprj.dto.MovieDTO;
import com.example.demoprj.entity.*;
import com.example.demoprj.repository.GenreRepository;
import com.example.demoprj.repository.MovieRepository;
import com.example.demoprj.repository.RoomRepository;
import com.example.demoprj.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final RoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;

    public MovieService(
            MovieRepository movieRepository,
            GenreRepository genreRepository,
            RoomRepository roomRepository,
            ShowtimeRepository showtimeRepository
    ) {
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.roomRepository = roomRepository;
        this.showtimeRepository = showtimeRepository;
    }

    // ================= GET ALL =================
    public List<MovieDTO> getAllMovies() {
        return movieRepository.findAll().stream()
                .map(this::convertToDTO)
                .toList();
    }

    // ================= GET BY ID =================
    public MovieDTO getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found"));
        return convertToDTO(movie);
    }

    // ================= CREATE MOVIE + AUTO SHOWTIME =================
    @Transactional
    public void createMovie(MovieDTO movieDTO) {

        Genre genre = genreRepository.findById(movieDTO.getGenreId())
                .orElseThrow(() -> new RuntimeException("Genre not found"));

        Movie movie = new Movie();
        movie.setTitle(movieDTO.getTitle());
        movie.setDescription(movieDTO.getDescription());
        movie.setDuration(movieDTO.getDuration());
        movie.setDirector(movieDTO.getDirector());
        movie.setCast(movieDTO.getCast());
        movie.setPosterUrl(movieDTO.getPosterUrl());
        movie.setReleaseDate(movieDTO.getReleaseDate());
        movie.setGenre(genre);

        movieRepository.save(movie);

        // 🔥 AUTO CREATE SHOWTIME
        createDefaultShowtimes(movie);

    }

    // ================= UPDATE =================
    @Transactional
    public void updateMovie(Long id, MovieDTO movieDTO) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        Genre genre = genreRepository.findById(movieDTO.getGenreId())
                .orElseThrow(() -> new RuntimeException("Genre not found"));

        movie.setTitle(movieDTO.getTitle());
        movie.setDescription(movieDTO.getDescription());
        movie.setDuration(movieDTO.getDuration());
        movie.setDirector(movieDTO.getDirector());
        movie.setCast(movieDTO.getCast());
        movie.setPosterUrl(movieDTO.getPosterUrl());
        movie.setReleaseDate(movieDTO.getReleaseDate());
        movie.setGenre(genre);

        movie = movieRepository.save(movie);

    }

    // ================= DELETE =================
    @Transactional
    public void deleteMovie(Long id) {

        if (!showtimeRepository.findByMovieId(id).isEmpty()) {
            throw new RuntimeException("Không thể xóa phim đã có suất chiếu");
        }

        movieRepository.deleteById(id);
    }

    // ================= DTO MAPPING (SAFE) =================
    private MovieDTO convertToDTO(Movie movie) {

        MovieDTO dto = new MovieDTO();

        dto.setId(movie.getId());
        dto.setTitle(movie.getTitle());
        dto.setDescription(movie.getDescription());
        dto.setDuration(movie.getDuration());
        dto.setDirector(movie.getDirector());
        dto.setCast(movie.getCast());
        dto.setPosterUrl(movie.getPosterUrl());
        dto.setReleaseDate(movie.getReleaseDate());

        if (movie.getGenre() != null) {
            dto.setGenreId(movie.getGenre().getId());
            dto.setGenreName(movie.getGenre().getName());
        } else {
            dto.setGenreId(null);
            dto.setGenreName("N/A");
        }

        return dto;
    }

    // ================= AUTO SHOWTIME =================
    private void createDefaultShowtimes(Movie movie) {

        List<Room> rooms = roomRepository.findAll();

        if (rooms.isEmpty()) return;

        LocalDateTime base = LocalDateTime.now()
                .plusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0);

        for (int i = 0; i < rooms.size(); i++) {

            Showtime st = new Showtime();
            st.setMovie(movie);
            st.setRoom(rooms.get(i));

            LocalDateTime start = base.plusHours((long) i * 3);

            st.setStartTime(start);
            st.setEndTime(start.plusMinutes(movie.getDuration()).plusMinutes(15));
            st.setStatus(ShowtimeStatus.AVAILABLE);

            showtimeRepository.save(st);
        }
    }
}