package com.example.demoprj.controller;

import com.example.demoprj.dto.MovieDTO;
import com.example.demoprj.dto.ShowtimeDTO;
import com.example.demoprj.service.MovieService;
import com.example.demoprj.service.ShowtimeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movies")
public class MovieApiController {

    private final ShowtimeService showtimeService;
    private final MovieService movieService;

    public MovieApiController(
            ShowtimeService showtimeService,
            MovieService movieService
    ) {
        this.showtimeService = showtimeService;
        this.movieService = movieService;
    }

    /**
     * DEBUG API
     */
    @GetMapping("/debug/all-showtimes")
    public List<ShowtimeDTO> debugAllShowtimes() {

        List<ShowtimeDTO> all =
                showtimeService.getAllShowtimes();

        System.out.println("========== DEBUG SHOWTIMES ==========");

        all.forEach(st -> System.out.println(
                "Movie: " + st.getMovieTitle()
                        + " | Status: " + st.getStatus()
                        + " | Start: " + st.getStartTime()
        ));

        System.out.println("=====================================");

        return all;
    }

    /**
     * API HOME PAGE
     */
    @GetMapping("/with-showtimes")
    public List<MovieShowtimeResponse> getMoviesWithShowtimes() {

        // tất cả phim
        List<MovieDTO> movies =
                movieService.getAllMovies();

        // tất cả suất chiếu
        List<ShowtimeDTO> allShowtimes =
                showtimeService.getAllShowtimes();

        List<MovieShowtimeResponse> response =
                new ArrayList<>();

        for (MovieDTO movie : movies) {

            // lọc suất chiếu theo movie
            List<ShowtimeDTO> movieShowtimes =
                    allShowtimes.stream()
                            .filter(st ->

                                    // đúng movie
                                    st.getMovieId()
                                            .equals(movie.getId())

                                            // chỉ ẩn suất chiếu đã qua giờ
                                            && st.getStartTime()
                                            .isAfter(LocalDateTime.now())

                                            // vẫn giữ AVAILABLE / SOLD_OUT để UI hiển thị trạng thái
                                            && st.getStatus() != null

                            )
                            .collect(Collectors.toList());

            // KHÔNG bỏ phim nếu chưa có suất chiếu
            MovieShowtimeResponse item =
                    new MovieShowtimeResponse();

            item.setId(movie.getId());

            item.setTitle(movie.getTitle());

            item.setDescription(movie.getDescription());

            item.setDuration(movie.getDuration());

            item.setPosterUrl(movie.getPosterUrl());

            item.setShowtimes(movieShowtimes);

            response.add(item);
        }

        System.out.println(
                "Movies returned: " + response.size()
        );

        return response;
    }

    /**
     * RESPONSE DTO
     */
    public static class MovieShowtimeResponse {

        private Long id;

        private String title;

        private String description;

        private Integer duration;

        private String posterUrl;

        private List<ShowtimeDTO> showtimes;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getDuration() {
            return duration;
        }

        public void setDuration(Integer duration) {
            this.duration = duration;
        }

        public String getPosterUrl() {
            return posterUrl;
        }

        public void setPosterUrl(String posterUrl) {
            this.posterUrl = posterUrl;
        }

        public List<ShowtimeDTO> getShowtimes() {
            return showtimes;
        }

        public void setShowtimes(List<ShowtimeDTO> showtimes) {
            this.showtimes = showtimes;
        }
    }
}