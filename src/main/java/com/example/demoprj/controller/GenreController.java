package com.example.demoprj.controller;

import com.example.demoprj.entity.Genre;
import com.example.demoprj.service.GenreService;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/genres")
@PreAuthorize("hasRole('ADMIN')")
public class GenreController {

    private final GenreService genreService;

    public GenreController(GenreService genreService) {
        this.genreService = genreService;
    }

    @GetMapping
    public String listGenres(Model model) {
        List<Genre> genres = genreService.getAllGenres();
        model.addAttribute("genres", genres);
        return "admin/genres/list";
    }

    @GetMapping("/create")
    public String createGenreForm(Model model) {
        model.addAttribute("genre", new Genre());
        return "admin/genres/create";
    }

    @PostMapping("/create")
    public String createGenre(@ModelAttribute Genre genre, RedirectAttributes redirectAttributes) {
        try {
            genreService.createGenre(genre);
            redirectAttributes.addFlashAttribute("success", "Thể loại đã được tạo thành công!");
            return "redirect:/admin/genres";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/genres/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String editGenreForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Genre genre = genreService.getGenreById(id);
            model.addAttribute("genre", genre);
            return "admin/genres/edit";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Thể loại không tồn tại!");
            return "redirect:/admin/genres";
        }
    }

    @PostMapping("/edit/{id}")
    public String updateGenre(@PathVariable Long id, @ModelAttribute Genre genre, RedirectAttributes redirectAttributes) {
        try {
            genreService.updateGenre(id, genre);
            redirectAttributes.addFlashAttribute("success", "Thể loại đã được cập nhật thành công!");
            return "redirect:/admin/genres";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
            return "redirect:/admin/genres/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteGenre(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            genreService.deleteGenre(id);
            redirectAttributes.addFlashAttribute("success", "Thể loại đã được xóa thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/genres";
    }
}

