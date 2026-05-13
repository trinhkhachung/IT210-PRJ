package com.example.demoprj.controller;

import com.example.demoprj.dto.LoginRequest;
import com.example.demoprj.dto.RegisterRequest;
import com.example.demoprj.dto.UserProfileDTO;
import com.example.demoprj.entity.User;
import com.example.demoprj.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ====================== REGISTER ======================

    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute(
                "registerRequest",
                new RegisterRequest()
        );

        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute RegisterRequest request,
            BindingResult result,
            Model model
    ) {

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {

            userService.register(request);

            model.addAttribute(
                    "success",
                    "Đăng ký thành công! Vui lòng đăng nhập."
            );

            model.addAttribute(
                    "loginRequest",
                    new LoginRequest()
            );

            return "auth/login";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            return "auth/register";
        }
    }

    // ====================== LOGIN ======================

    @GetMapping("/login")
    public String showLoginForm(Model model) {

        model.addAttribute(
                "loginRequest",
                new LoginRequest()
        );

        return "auth/login";
    }

    // ====================== PROFILE ======================

    @GetMapping("/profile")
    public String showProfile(
            Authentication authentication,
            Model model
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        User currentUser =
                (User) authentication.getPrincipal();

        if (currentUser == null
                || currentUser.getId() == null) {

            return "redirect:/login";
        }

        try {

            UserProfileDTO profile =
                    userService.getProfile(
                            currentUser.getId()
                    );

            model.addAttribute(
                    "profile",
                    profile
            );

            return "profile";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Không thể tải hồ sơ: "
                            + e.getMessage()
            );

            return "home";
        }
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            Authentication authentication,
            @ModelAttribute UserProfileDTO dto,
            Model model
    ) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return "redirect:/login";
        }

        User currentUser =
                (User) authentication.getPrincipal();

        if (currentUser == null
                || currentUser.getId() == null) {

            return "redirect:/login";
        }

        try {

            UserProfileDTO updated =
                    userService.updateProfile(
                            currentUser.getId(),
                            dto
                    );

            model.addAttribute(
                    "profile",
                    updated
            );

            model.addAttribute(
                    "success",
                    "Cập nhật hồ sơ thành công!"
            );

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "profile";
    }
}