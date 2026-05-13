package com.example.demoprj.config;

import com.example.demoprj.entity.*;
import com.example.demoprj.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final GenreRepository genreRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;

    public DataSeeder(
            GenreRepository genreRepository,
            MovieRepository movieRepository,
            RoomRepository roomRepository,
            ShowtimeRepository showtimeRepository,
            SeatRepository seatRepository
    ) {
        this.genreRepository = genreRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
    }

    @Override
    public void run(String... args) {

        if (movieRepository.count() > 0) {
            return;
        }

        System.out.println("\n========== SEEDING DATA ==========\n");

        // ================= GENRES =================
        List<Genre> genres = new ArrayList<>();

        String[] genreNames = {
                "Hành động", "Kinh dị", "Tình cảm", "Hài hước",
                "Hoạt hình", "Viễn tưởng", "Bí ẩn", "Thể thao"
        };

        for (String name : genreNames) {
            Genre genre = new Genre();
            genre.setName(name);
            genres.add(genreRepository.save(genre));
        }

        System.out.println("✓ Created " + genres.size() + " genres");

        // ================= MOVIES (20 PHIM RANDOM) =================
        String[][] movieData = {
                {"Avengers Endgame", "Siêu anh hùng Marvel", "Anthony Russo", "Robert Downey Jr", "0"},
                {"Spider-Man No Way Home", "Người nhện đa vũ trụ", "Jon Watts", "Tom Holland", "1"},
                {"The Batman", "Hiệp sĩ bóng đêm", "Matt Reeves", "Robert Pattinson", "2"},
                {"Titanic", "Tình cảm kinh điển", "James Cameron", "Leonardo DiCaprio", "3"},
                {"Avatar", "Hành tinh Pandora", "James Cameron", "Sam Worthington", "4"},
                {"Fast & Furious 10", "Đua xe hành động", "Louis Leterrier", "Vin Diesel", "5"},
                {"Doctor Strange", "Phù thủy tối thượng", "Scott Derrickson", "Benedict Cumberbatch", "6"},
                {"Iron Man", "Người sắt", "Jon Favreau", "Robert Downey Jr", "7"},
                {"Thor Ragnarok", "Thần sấm", "Taika Waititi", "Chris Hemsworth", "8"},
                {"Black Panther", "Chiến binh Wakanda", "Ryan Coogler", "Chadwick Boseman", "9"},
                {"Joker", "Phản diện Gotham", "Todd Phillips", "Joaquin Phoenix", "10"},
                {"Interstellar", "Du hành vũ trụ", "Christopher Nolan", "Matthew McConaughey", "11"},
                {"Inception", "Giấc mơ chồng giấc mơ", "Christopher Nolan", "Leonardo DiCaprio", "12"},
                {"The Conjuring", "Ám ảnh kinh hoàng", "James Wan", "Vera Farmiga", "13"},
                {"Annabelle", "Búp bê ma ám", "John R. Leonetti", "Annabelle Wallis", "14"},
                {"Despicable Me", "Kẻ cắp mặt trăng", "Pierre Coffin", "Steve Carell", "15"},
                {"Minions", "Minions vui nhộn", "Kyle Balda", "Pierre Coffin", "16"},
                {"Kung Fu Panda", "Gấu trúc võ thuật", "Mark Osborne", "Jack Black", "17"},
                {"Frozen", "Nữ hoàng băng giá", "Chris Buck", "Idina Menzel", "18"},
                {"Doraemon Movie", "Chú mèo máy", "Toei Animation", "Doraemon", "19"}
        };

        List<Movie> movies = new ArrayList<>();

        for (int i = 0; i < movieData.length; i++) {

            Movie movie = new Movie();
            movie.setTitle(movieData[i][0]);
            movie.setDescription(movieData[i][1]);
            movie.setDirector(movieData[i][2]);
            movie.setCast(movieData[i][3]);
            movie.setDuration(90 + (i * 3));
            movie.setReleaseDate(LocalDate.now().minusDays(i * 5));

            // 🔥 poster không lỗi
            movie.setPosterUrl("https://picsum.photos/seed/movie" + i + "/300/450");

            movie.setGenre(genres.get(i % genres.size()));

            movies.add(movieRepository.save(movie));
        }

        System.out.println("✓ Created " + movies.size() + " movies");

        // ================= ROOMS =================
        List<Room> rooms = new ArrayList<>();

        for (int i = 1; i <= 3; i++) {
            Room room = new Room();
            room.setName("Phòng " + i);
            room.setCapacity(50);
            room = roomRepository.save(room);
            rooms.add(room);

            for (char row = 'A'; row <= 'E'; row++) {
                for (int col = 1; col <= 10; col++) {
                    Seat seat = new Seat();
                    seat.setRoom(room);
                    seat.setSeatNumber(row + String.valueOf(col));
                    seat.setAvailable(true);
                    seatRepository.save(seat);
                }
            }
        }

        System.out.println("✓ Created rooms + seats");

        // ================= SHOWTIMES =================
        int showtimeCount = 0;
        LocalDateTime baseTime = LocalDateTime.now()
                .plusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0);

        for (int day = 0; day < 3; day++) {
            for (int roomIdx = 0; roomIdx < rooms.size(); roomIdx++) {
                for (int slot = 0; slot < 3; slot++) {

                    Showtime showtime = new Showtime();

                    Movie movie = movies.get((day + roomIdx + slot) % movies.size());

                    showtime.setMovie(movie);

                    LocalDateTime startTime = baseTime
                            .plusDays(day)
                            .plusHours(slot * 3);

                    showtime.setStartTime(startTime);
                    showtime.setEndTime(startTime.plusMinutes(movie.getDuration()).plusMinutes(15));

                    showtime.setRoom(rooms.get(roomIdx));
                    showtime.setStatus(ShowtimeStatus.AVAILABLE);

                    showtimeRepository.save(showtime);
                    showtimeCount++;
                }
            }
        }

        System.out.println("✓ Created " + showtimeCount + " showtimes");

        System.out.println("\n========== SEEDING DONE ==========\n");
    }
}