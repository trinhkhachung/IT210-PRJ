package com.example.demoprj.controller;

import com.example.demoprj.dto.MovieDTO;
import com.example.demoprj.entity.Showtime;
import com.example.demoprj.service.MovieService;
import com.example.demoprj.service.ShowtimeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class UserMovieController {

    private final MovieService movieService;
    private final ShowtimeService showtimeService;

    public UserMovieController(
            MovieService movieService,
            ShowtimeService showtimeService
    ) {
        this.movieService = movieService;
        this.showtimeService = showtimeService;
    }

    /**
     * Trang chủ user
     */
    @GetMapping({"/", "/home"})
    public String home(Model model) {

        List<MovieDTO> movies =
                movieService.getAllMovies();

        model.addAttribute("movies", movies);

        return "home";
    }

    /**
     * Chi tiết phim
     */
    @GetMapping("/movies/{id}")
    public String movieDetail(
            @PathVariable Long id,
            Model model
    ) {

        MovieDTO movie =
                movieService.getMovieById(id);

        List<Showtime> showtimes =
                showtimeService
                        .getVisibleShowtimesByMovie(id);

        model.addAttribute("movie", movie);
        model.addAttribute("showtimes", showtimes);

        return "movie/detail";
    }
}