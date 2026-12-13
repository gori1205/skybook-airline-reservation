
package com.airline.reservation.controller;

import com.airline.reservation.entity.Booking;
import com.airline.reservation.entity.Passenger;
import com.airline.reservation.service.BookingService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Request DTO for booking
    public static class BookingRequest {

        private Long userId;
        private Long flightId;
        private List<PassengerRequest> passengers;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getFlightId() {
            return flightId;
        }

        public void setFlightId(Long flightId) {
            this.flightId = flightId;
        }

        public List<PassengerRequest> getPassengers() {
            return passengers;
        }

        public void setPassengers(List<PassengerRequest> passengers) {
            this.passengers = passengers;
        }
    }

    // Request DTO for passenger details
    public static class PassengerRequest {

        private String passengerName;
        private Integer age;
        private String gender;

        public String getPassengerName() {
            return passengerName;
        }

        public void setPassengerName(String passengerName) {
            this.passengerName = passengerName;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }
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

    // 1. Book a flight
    @PostMapping
    public ResponseEntity<?> bookFlight(
            @RequestBody BookingRequest request,
            HttpSession session) {

        try {

            Long loggedInUserId = getLoggedInUserId(session);

            if (request == null
                    || request.getFlightId() == null
                    || request.getPassengers() == null
                    || request.getPassengers().isEmpty()) {

                return ResponseEntity.badRequest().body(
                        Map.of("message",
                                "Flight and passenger details are required.")
                );
            }

            List<Passenger> passengers = new ArrayList<>();

            for (PassengerRequest data : request.getPassengers()) {

                if (data == null
                        || data.getPassengerName() == null
                        || data.getPassengerName().isBlank()
                        || data.getAge() == null
                        || data.getAge() <= 0
                        || data.getGender() == null
                        || data.getGender().isBlank()) {

                    return ResponseEntity.badRequest().body(
                            Map.of("message",
                                    "Please provide valid passenger details.")
                    );
                }

                Passenger passenger = new Passenger();
                passenger.setPassengerName(data.getPassengerName().trim());
                passenger.setAge(data.getAge());
                passenger.setGender(data.getGender().trim());

                passengers.add(passenger);
            }

            // Never trust userId supplied by the frontend.
            // Use the authenticated session user ID.
            Booking booking = bookingService.bookFlight(
                    loggedInUserId,
                    request.getFlightId(),
                    passengers
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Flight booked successfully!");
            response.put("bookingId", booking.getBookingId());
            response.put("totalAmount", booking.getTotalAmount());
            response.put("bookingStatus", booking.getBookingStatus());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (RuntimeException e) {

            return ResponseEntity.status(
                    "Please login first!".equals(e.getMessage())
                            ? HttpStatus.UNAUTHORIZED
                            : HttpStatus.BAD_REQUEST
            ).body(
                    Map.of("message",
                            e.getMessage() != null
                                    ? e.getMessage()
                                    : "Unable to book flight.")
            );
        }
    }

    // 2. Get all bookings - disabled until admin authorization is implemented
    // 2. Get all bookings - ADMIN ONLY
@GetMapping
public ResponseEntity<?> getAllBookings(HttpSession session) {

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

    return ResponseEntity.ok(bookingService.getAllBookings());
}

    // 3. Get booking by ID - only booking owner can access
    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(
            @PathVariable Long id,
            HttpSession session) {

        try {

            Long userId = getLoggedInUserId(session);

            Booking booking = bookingService.getBookingById(id);

            if (!isBookingOwner(booking, userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        Map.of("message",
                                "You are not authorized to view this booking.")
                );
            }

            return ResponseEntity.ok(booking);

        } catch (RuntimeException e) {

            if ("Please login first!".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("message", e.getMessage())
                );
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Booking not found.")
            );
        }
    }

    // 4. Get bookings of logged-in user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsByUser(
            @PathVariable Long userId,
            HttpSession session) {

        try {

            Long loggedInUserId = getLoggedInUserId(session);

            // Ignore the userId in the URL.
            // Always return bookings for the logged-in user.
            return ResponseEntity.ok(
                    bookingService.getBookingsByUser(loggedInUserId)
            );

        } catch (RuntimeException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Map.of("message", e.getMessage())
            );
        }
    }

    // 5. Get passengers - only booking owner can access
    @GetMapping("/{id}/passengers")
    public ResponseEntity<?> getPassengersByBooking(
            @PathVariable Long id,
            HttpSession session) {

        try {

            Long userId = getLoggedInUserId(session);

            Booking booking = bookingService.getBookingById(id);

            if (!isBookingOwner(booking, userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        Map.of("message",
                                "You are not authorized to view these passengers.")
                );
            }

            List<Passenger> passengers =
                    bookingService.getPassengersByBooking(id);

            return ResponseEntity.ok(passengers);

        } catch (RuntimeException e) {

            if ("Please login first!".equals(e.getMessage())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                        Map.of("message", e.getMessage())
                );
            }

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("message", "Booking or passengers not found.")
            );
        }
    }

    // 6. Cancel booking - only booking owner can cancel
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long id,
            HttpSession session) {

        try {

            Long userId = getLoggedInUserId(session);

            Booking existingBooking = bookingService.getBookingById(id);

            if (!isBookingOwner(existingBooking, userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                        Map.of("message",
                                "You are not authorized to cancel this booking.")
                );
            }

            Booking booking = bookingService.cancelBooking(id);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Booking cancelled successfully!");
            response.put("bookingId", booking.getBookingId());
            response.put("bookingStatus", booking.getBookingStatus());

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
                                    : "Unable to cancel booking.")
            );
        }
    }
}
