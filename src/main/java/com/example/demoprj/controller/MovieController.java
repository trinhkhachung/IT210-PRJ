package com.example.demoprj.controller;

import com.example.demoprj.dto.MovieDTO;
import com.example.demoprj.service.GenreService;
import com.example.demoprj.service.MovieService;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/movies")
@PreAuthorize("hasRole('ADMIN')")
public class MovieController {

    private final MovieService movieService;
    private final GenreService genreService;

    public MovieController(MovieService movieService, GenreService genreService) {
        this.movieService = movieService;
        this.genreService = genreService;
    }

    @GetMapping
    public String listMovies(Model model) {
        List<MovieDTO> movies = movieService.getAllMovies();
        model.addAttribute("movies", movies);
        return "admin/movies/list";
    }

    @GetMapping("/create")
    public String createMovieForm(Model model) {
        model.addAttribute("movie", new MovieDTO());
        model.addAttribute("genres", genreService.getAllGenres());
        return "admin/movies/create";
    }

    @PostMapping("/create")
    public String createMovie(@ModelAttribute MovieDTO movieDTO, RedirectAttributes redirectAttributes) {
        try {
            movieService.createMovie(movieDTO);
            redirectAttributes.addFlashAttribute("success", "Phim đã được tạo thành công!");
            return "redirect:/admin/movies";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/movies/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String editMovieForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            MovieDTO movie = movieService.getMovieById(id);
            model.addAttribute("movie", movie);
            model.addAttribute("genres", genreService.getAllGenres());
            return "admin/movies/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Phim không tồn tại!");
            return "redirect:/admin/movies";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateMovie(@PathVariable Long id, @ModelAttribute MovieDTO movieDTO, RedirectAttributes redirectAttributes) {
        try {
            movieService.updateMovie(id, movieDTO);
            redirectAttributes.addFlashAttribute("success", "Phim đã được cập nhật thành công!");
            return "redirect:/admin/movies";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/movies/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteMovie(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            movieService.deleteMovie(id);
            redirectAttributes.addFlashAttribute("success", "Phim đã được xóa thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/movies";
    }
}
