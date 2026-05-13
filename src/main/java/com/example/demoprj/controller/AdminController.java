package com.example.demoprj.controller;

import com.example.demoprj.dto.AdminDashboardDTO;
import com.example.demoprj.entity.Role;
import com.example.demoprj.entity.User;
import com.example.demoprj.service.AdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping({"", "/"})
    public String redirectToDashboard() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("dashboard", adminService.getDashboard());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(@RequestParam(value = "role", required = false) Role role,
                        @AuthenticationPrincipal User currentUser,
                        Model model) {
        AdminDashboardDTO dashboard = adminService.getDashboard();
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("users", adminService.getUsers(role));
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedRole", role);
        model.addAttribute("currentUserId", currentUser != null ? currentUser.getId() : null);
        return "admin/users/list";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable Long id,
                                 @RequestParam Role role,
                                 @RequestParam(value = "filterRole", required = false) Role filterRole,
                                 @AuthenticationPrincipal User currentUser,
                                 RedirectAttributes redirectAttributes) {
        try {
            adminService.updateUserRole(id, role, currentUser != null ? currentUser.getId() : null);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật quyền người dùng!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }

        if (filterRole != null) {
            return "redirect:/admin/users?role=" + filterRole.name();
        }
        return "redirect:/admin/users";
    }
}

