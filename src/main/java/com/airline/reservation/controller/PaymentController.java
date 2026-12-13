
package com.airline.reservation.controller;

import com.airline.reservation.entity.Booking;
import com.airline.reservation.entity.Payment;
import com.airline.reservation.service.BookingService;
import com.airline.reservation.service.PaymentService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final BookingService bookingService;

    public PaymentController(
            PaymentService paymentService,
            BookingService bookingService) {

        this.paymentService = paymentService;
        this.bookingService = bookingService;
    }

    // Get logged-in user's ID from server session
    private Long getLoggedInUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (!(userId instanceof Long)) {
            throw new RuntimeException("Please login first!");
        }

        return (Long) userId;
    }

    // Check whether booking belongs to logged-in user
    private boolean isBookingOwner(Booking booking, Long userId) {

        return booking != null
                && booking.getUser() != null
                && booking.getUser().getUserId() != null
                && booking.getUser().getUserId().equals(userId);
    }

    // 1. Make payment for own booking
    @PostMapping
    public ResponseEntity<?> makePayment(
            @RequestBody Map<String, Object> request,
            HttpSession session) {

        try {

            Long userId = getLoggedInUserId(session);

            if (request == null
                    || request.get("bookingId") == null
                    || request.get("paymentMethod") == null) {

                return ResponseEntity.badRequest().body(
                        Map.of("message",
                                "Booking ID and payment method are required.")
                );
            }

            Long bookingId = Long.valueOf(
                    request.get("bookingId").toString()
            );

            String paymentMethod = request.get("paymentMethod")
                    .toString()
                    .trim()
                    .toUpperCase();

            if (!List.of("UPI", "CARD", "NETBANKING")
                    .contains(paymentMethod)) {

                return ResponseEntity.badRequest().body(
                        Map.of("message", "Invalid payment method.")
                );
            }

            Booking booking = bookingService.getBookingById(bookingId);

            if (!isBookingOwner(booking, userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        Map.of("message",
                                "You cannot pay for another user's booking.")
                );
            }

            Payment payment = paymentService.makePayment(
                    bookingId,
                    paymentMethod
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Payment successful!");
            response.put("paymentId", payment.getPaymentId());
            response.put("bookingId", bookingId);
            response.put("amount", payment.getAmount());
            response.put("paymentStatus", payment.getPaymentStatus());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {

            if ("Please login first!".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("message", e.getMessage())
                );
            }

            return ResponseEntity.badRequest().body(
                    Map.of("message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to process payment.")
            );
        }
    }

    // 2. Get all payments - disabled until admin authorization is implemented
    // 2. Get all payments - ADMIN ONLY
@GetMapping
public ResponseEntity<?> getAllPayments(HttpSession session) {

    Long userId = (Long) session.getAttribute("userId");
    String role = (String) session.getAttribute("userRole");

    if (userId == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("message", "Please login first!")
        );
    }

    if (!"ADMIN".equals(role)) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of("message", "Admin privileges required!")
        );
    }

    return ResponseEntity.ok(paymentService.getAllPayments());
}

    // 3. Get payment history for own booking only
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<?> getPaymentsByBooking(
            @PathVariable Long bookingId,
            HttpSession session) {

        try {

            Long userId = getLoggedInUserId(session);

            Booking booking = bookingService.getBookingById(bookingId);

            if (!isBookingOwner(booking, userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        Map.of("message",
                                "You cannot view another user's payment history.")
                );
            }

            List<Payment> payments =
                    paymentService.getPaymentsByBooking(bookingId);

            return ResponseEntity.ok(payments);

        } catch (RuntimeException e) {

            if ("Please login first!".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("message", e.getMessage())
                );
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Booking or payment records not found.")
            );
        }
    }
}
