
package com.airline.reservation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Home page
    @GetMapping("/")
    public String homePage() {
        return "index";
    }

    // Flights page
    @GetMapping("/flights")
    public String flightsPage() {
        return "flights";
    }

    // Booking page
    @GetMapping("/booking")
    public String bookingPage() {
        return "booking";
    }

    // My Bookings page
    @GetMapping("/my-bookings")
    public String myBookingsPage() {
        return "my-bookings";
    }

    // Payments page
    @GetMapping("/payments")
    public String paymentsPage() {
        return "payments";
    }

    // Login page
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Registration page
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }
}
