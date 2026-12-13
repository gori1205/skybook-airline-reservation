
package com.airline.reservation.controller;

import com.airline.reservation.entity.Flight;
import com.airline.reservation.service.FlightService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;

    public FlightController(FlightService flightService) {
        this.flightService = flightService;
    }

    // Check administrator authorization
    private ResponseEntity<?> checkAdmin(HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return errorResponse(
                    "Please login first!",
                    HttpStatus.UNAUTHORIZED
            );
        }

        String role = (String) session.getAttribute("userRole");

        if (!"ADMIN".equals(role)) {
            return errorResponse(
                    "Access denied! Admin privileges required.",
                    HttpStatus.FORBIDDEN
            );
        }

        return null;
    }

    // Add a new flight - ADMIN ONLY
    @PostMapping
    public ResponseEntity<?> addFlight(
            @RequestBody Flight flight,
            HttpSession session) {

        ResponseEntity<?> access = checkAdmin(session);

        if (access != null) return access;

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(flightService.addFlight(flight));

        } catch (RuntimeException e) {
            return errorResponse(
                    e.getMessage(),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    // Get all flights - PUBLIC
    @GetMapping
    public ResponseEntity<List<Flight>> getAllFlights() {

        return ResponseEntity.ok(
                flightService.getAllFlights()
        );
    }

    // Get flight by ID - PUBLIC
    @GetMapping("/{id}")
    public ResponseEntity<?> getFlightById(@PathVariable Long id) {

        try {
            return ResponseEntity.ok(
                    flightService.getFlightById(id)
            );

        } catch (RuntimeException e) {
            return errorResponse(
                    e.getMessage(),
                    HttpStatus.NOT_FOUND
            );
        }
    }

    // Search flights - PUBLIC
    @GetMapping("/search")
    public ResponseEntity<List<Flight>> searchFlights(
            @RequestParam Long sourceAirportId,
            @RequestParam Long destinationAirportId) {

        return ResponseEntity.ok(
                flightService.searchFlights(
                        sourceAirportId,
                        destinationAirportId
                )
        );
    }

    // Get available flights - PUBLIC
    @GetMapping("/available")
    public ResponseEntity<List<Flight>> getAvailableFlights() {

        return ResponseEntity.ok(
                flightService.getAvailableFlights()
        );
    }

    // Update flight - ADMIN ONLY
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFlight(
            @PathVariable Long id,
            @RequestBody Flight flight,
            HttpSession session) {

        ResponseEntity<?> access = checkAdmin(session);

        if (access != null) return access;

        try {
            return ResponseEntity.ok(
                    flightService.updateFlight(id, flight)
            );

        } catch (RuntimeException e) {
            return errorResponse(
                    e.getMessage(),
                    HttpStatus.BAD_REQUEST
            );
        }
    }

    // Delete flight - ADMIN ONLY
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFlight(
            @PathVariable Long id,
            HttpSession session) {

        ResponseEntity<?> access = checkAdmin(session);

        if (access != null) return access;

        try {
            flightService.deleteFlight(id);

            Map<String, String> response = new HashMap<>();
            response.put(
                    "message",
                    "Flight deleted successfully!"
            );

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return errorResponse(
                    e.getMessage(),
                    HttpStatus.NOT_FOUND
            );
        }
    }

    // Common error response
    private ResponseEntity<Map<String, String>> errorResponse(
            String message,
            HttpStatus status) {

        Map<String, String> response = new HashMap<>();
        response.put("message", message);

        return ResponseEntity.status(status).body(response);
    }
}
