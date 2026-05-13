package com.example.demoprj.controller;

import com.example.demoprj.dto.ShowtimeDTO;
import com.example.demoprj.service.MovieService;
import com.example.demoprj.service.RoomService;
import com.example.demoprj.service.ShowtimeService;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/showtimes")
@PreAuthorize("hasRole('ADMIN')")
public class ShowtimeController {

    private final ShowtimeService showtimeService;
    private final MovieService movieService;
    private final RoomService roomService;

    public ShowtimeController(ShowtimeService showtimeService, MovieService movieService, RoomService roomService) {
        this.showtimeService = showtimeService;
        this.movieService = movieService;
        this.roomService = roomService;
    }

    @GetMapping
    public String listShowtimes(Model model) {
        List<ShowtimeDTO> showtimes = showtimeService.getAllShowtimes();
        model.addAttribute("showtimes", showtimes);
        return "admin/showtimes/list";
    }

    @GetMapping("/create")
    public String createShowtimeForm(Model model) {
        model.addAttribute("showtime", new ShowtimeDTO());
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("rooms", roomService.getAllRooms());
        return "admin/showtimes/create";
    }

    @PostMapping("/create")
    public String createShowtime(@ModelAttribute ShowtimeDTO showtimeDTO, RedirectAttributes redirectAttributes) {
        try {
            showtimeService.createShowtime(showtimeDTO);
            redirectAttributes.addFlashAttribute("success", "Suất chiếu đã được tạo thành công!");
            return "redirect:/admin/showtimes";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/showtimes/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String editShowtimeForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            ShowtimeDTO showtime = showtimeService.getShowtimeById(id);
            model.addAttribute("showtime", showtime);
            model.addAttribute("movies", movieService.getAllMovies());
            model.addAttribute("rooms", roomService.getAllRooms());
            return "admin/showtimes/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Suất chiếu không tồn tại!");
            return "redirect:/admin/showtimes";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateShowtime(@PathVariable Long id, @ModelAttribute ShowtimeDTO showtimeDTO, RedirectAttributes redirectAttributes) {
        try {
            showtimeService.updateShowtime(id, showtimeDTO);
            redirectAttributes.addFlashAttribute("success", "Suất chiếu đã được cập nhật thành công!");
            return "redirect:/admin/showtimes";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/showtimes/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteShowtime(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            showtimeService.deleteShowtime(id);
            redirectAttributes.addFlashAttribute("success", "Suất chiếu đã được xóa thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/showtimes";
    }
}
