
package com.airline.reservation.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    // Admin dashboard - ADMIN ONLY
    @GetMapping("/admin")
    public String adminDashboard(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String role = (String) session.getAttribute("userRole");

        // Check whether a user is logged in.
        if (userId == null) {
            return "redirect:/login";
        }

        // Only administrators can access this dashboard.
        if (!"ADMIN".equals(role)) {
            return "redirect:/";
        }

        return "admin";
    }
}
