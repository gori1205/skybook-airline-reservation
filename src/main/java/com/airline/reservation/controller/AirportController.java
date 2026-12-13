
package com.airline.reservation.controller;

import com.airline.reservation.entity.Airport;
import com.airline.reservation.service.AirportService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/airports")
@CrossOrigin(origins = "*")
public class AirportController {

    private final AirportService airportService;

    public AirportController(AirportService airportService) {
        this.airportService = airportService;
    }

    // Add airport
    @PostMapping
    public ResponseEntity<?> addAirport(@RequestBody Airport airport) {
        try {
            Airport savedAirport = airportService.addAirport(airport);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedAirport);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Get all airports
    @GetMapping
    public ResponseEntity<List<Airport>> getAllAirports() {
        return ResponseEntity.ok(airportService.getAllAirports());
    }

    // Get airport by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getAirportById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(airportService.getAirportById(id));
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    // Search airport by code
    @GetMapping("/code/{code}")
    public ResponseEntity<?> getAirportByCode(@PathVariable String code) {
        try {
            return ResponseEntity.ok(airportService.getAirportByCode(code));
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    // Delete airport
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAirport(@PathVariable Long id) {
        try {
            airportService.deleteAirport(id);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Airport deleted successfully!");

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}
