
package com.airline.reservation.service;

import com.airline.reservation.entity.Flight;
import com.airline.reservation.repository.FlightRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    // Validate flight details
    private void validateFlight(Flight flight) {

        if (flight == null) {
            throw new RuntimeException("Flight details are required!");
        }

        if (flight.getFlightNumber() == null ||
                flight.getFlightNumber().isBlank()) {
            throw new RuntimeException("Flight number is required!");
        }

        if (flight.getAirlineName() == null ||
                flight.getAirlineName().isBlank()) {
            throw new RuntimeException("Airline name is required!");
        }

        if (flight.getSourceAirport() == null ||
                flight.getSourceAirport().getAirportId() == null) {
            throw new RuntimeException("Source airport is required!");
        }

        if (flight.getDestinationAirport() == null ||
                flight.getDestinationAirport().getAirportId() == null) {
            throw new RuntimeException("Destination airport is required!");
        }

        if (flight.getSourceAirport().getAirportId()
                .equals(flight.getDestinationAirport().getAirportId())) {
            throw new RuntimeException(
                    "Source and destination airports cannot be the same!");
        }

        if (flight.getDepartureTime() == null ||
                flight.getArrivalTime() == null ||
                !flight.getArrivalTime().isAfter(flight.getDepartureTime())) {
            throw new RuntimeException(
                    "Arrival time must be after departure time!");
        }

        if (flight.getPrice() == null ||
                flight.getPrice().signum() <= 0) {
            throw new RuntimeException(
                    "Flight price must be greater than zero!");
        }

        if (flight.getTotalSeats() == null ||
                flight.getTotalSeats() <= 0) {
            throw new RuntimeException(
                    "Total seats must be greater than zero!");
        }
    }

    // Add a new flight
    public Flight addFlight(Flight flight) {

        validateFlight(flight);

        flight.setAvailableSeats(flight.getTotalSeats());

        return flightRepository.save(flight);
    }

    // Get all flights
    public List<Flight> getAllFlights() {

        return flightRepository.findAll();
    }

    // Get flight by ID
    public Flight getFlightById(Long flightId) {

        return flightRepository.findById(flightId)
                .orElseThrow(() ->
                        new RuntimeException("Flight not found!"));
    }

    // Search flights by source and destination
    public List<Flight> searchFlights(
            Long sourceAirportId,
            Long destinationAirportId) {

        if (sourceAirportId == null || destinationAirportId == null) {
            throw new RuntimeException("Airport IDs are required!");
        }

        if (sourceAirportId.equals(destinationAirportId)) {
            throw new RuntimeException(
                    "Source and destination cannot be the same!");
        }

        return flightRepository
                .findBySourceAirport_AirportIdAndDestinationAirport_AirportId(
                        sourceAirportId,
                        destinationAirportId
                );
    }

    // Get flights with available seats
    public List<Flight> getAvailableFlights() {

        return flightRepository.findByAvailableSeatsGreaterThan(0);
    }

    // Update an existing flight
    public Flight updateFlight(Long flightId, Flight updatedFlight) {

        Flight existingFlight = getFlightById(flightId);

        validateFlight(updatedFlight);

        int bookedSeats = existingFlight.getTotalSeats()
                - existingFlight.getAvailableSeats();

        if (updatedFlight.getTotalSeats() < bookedSeats) {
            throw new RuntimeException(
                    "Total seats cannot be less than already booked seats!");
        }

        existingFlight.setFlightNumber(
                updatedFlight.getFlightNumber());

        existingFlight.setAirlineName(
                updatedFlight.getAirlineName());

        existingFlight.setSourceAirport(
                updatedFlight.getSourceAirport());

        existingFlight.setDestinationAirport(
                updatedFlight.getDestinationAirport());

        existingFlight.setDepartureTime(
                updatedFlight.getDepartureTime());

        existingFlight.setArrivalTime(
                updatedFlight.getArrivalTime());

        existingFlight.setPrice(
                updatedFlight.getPrice());

        existingFlight.setTotalSeats(
                updatedFlight.getTotalSeats());

        existingFlight.setAvailableSeats(
                updatedFlight.getTotalSeats() - bookedSeats);

        return flightRepository.save(existingFlight);
    }

    // Delete a flight
    public void deleteFlight(Long flightId) {

        Flight flight = getFlightById(flightId);

        flightRepository.delete(flight);
    }
}
