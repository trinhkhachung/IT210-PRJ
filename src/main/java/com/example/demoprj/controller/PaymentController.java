package com.example.demoprj.controller;

import com.example.demoprj.dto.PaymentDTO;
import com.example.demoprj.entity.PaymentMethod;
import com.example.demoprj.entity.User;
import com.example.demoprj.service.PaymentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/payment")
@PreAuthorize("hasRole('CUSTOMER')")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/checkout/{bookingId}")
    public String checkoutPage(@PathVariable Long bookingId,
                               @AuthenticationPrincipal User user,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        try {
            PaymentDTO payment = paymentService.getPaymentByBookingId(bookingId);
            if (!payment.getUserFullName().equals(user.getFullName())) {
                redirectAttributes.addFlashAttribute("error", "Không có quyền truy cập");
                return "redirect:/booking";
            }
            model.addAttribute("payment", payment);
            model.addAttribute("methods", PaymentMethod.values());
            return "payment/checkout";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/booking";
        }
    }

    @PostMapping("/process/{bookingId}")
    public String processPayment(@PathVariable Long bookingId,
                                 @RequestParam PaymentMethod method,
                                 @AuthenticationPrincipal User user,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        try {
            PaymentDTO payment = paymentService.processPayment(bookingId, method);
            model.addAttribute("payment", payment);
            redirectAttributes.addFlashAttribute("success", "Thanh toán thành công!");
            return "redirect:/payment/receipt/" + bookingId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Thanh toán thất bại: " + e.getMessage());
            return "redirect:/payment/checkout/" + bookingId;
        }
    }

    @GetMapping("/receipt/{bookingId}")
    public String receiptPage(@PathVariable Long bookingId,
                              @AuthenticationPrincipal User user,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        try {
            PaymentDTO payment = paymentService.getPaymentByBookingId(bookingId);
            if (!payment.getUserFullName().equals(user.getFullName())) {
                redirectAttributes.addFlashAttribute("error", "Không có quyền truy cập");
                return "redirect:/booking";
            }
            model.addAttribute("payment", payment);
            return "payment/receipt";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/booking";
        }
    }

    @GetMapping("/history")
    public String paymentHistory(@AuthenticationPrincipal User user,
                                 Model model) {
        List<PaymentDTO> payments = paymentService.getUserPayments(user.getId());
        model.addAttribute("payments", payments);
        return "payment/history";
    }
}

