
package com.airline.reservation.service;

import com.airline.reservation.entity.Airport;
import com.airline.reservation.repository.AirportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AirportService {

    private final AirportRepository airportRepository;

    public AirportService(AirportRepository airportRepository) {
        this.airportRepository = airportRepository;
    }

    // Add airport
    public Airport addAirport(Airport airport) {
        if (airport.getAirportCode() == null ||
                airport.getAirportCode().isBlank()) {
            throw new RuntimeException("Airport code is required!");
        }

        if (airportRepository.existsByAirportCode(airport.getAirportCode())) {
            throw new RuntimeException("Airport code already exists!");
        }

        return airportRepository.save(airport);
    }

    // Get all airports
    public List<Airport> getAllAirports() {
        return airportRepository.findAll();
    }

    // Get airport by ID
    public Airport getAirportById(Long airportId) {
        return airportRepository.findById(airportId)
                .orElseThrow(() -> new RuntimeException("Airport not found!"));
    }

    // Search airport by code
    public Airport getAirportByCode(String airportCode) {
        return airportRepository.findByAirportCode(airportCode)
                .orElseThrow(() -> new RuntimeException("Airport not found!"));
    }

    // Delete airport
    public void deleteAirport(Long airportId) {
        Airport airport = getAirportById(airportId);
        airportRepository.delete(airport);
    }
}
