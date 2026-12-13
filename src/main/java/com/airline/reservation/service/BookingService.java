
package com.airline.reservation.service;

import com.airline.reservation.entity.*;
import com.airline.reservation.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final UserRepository userRepository;
    private final FlightRepository flightRepository;

    public BookingService(
            BookingRepository bookingRepository,
            PassengerRepository passengerRepository,
            UserRepository userRepository,
            FlightRepository flightRepository) {

        this.bookingRepository = bookingRepository;
        this.passengerRepository = passengerRepository;
        this.userRepository = userRepository;
        this.flightRepository = flightRepository;
    }

    // Book a flight
    @Transactional
    public Booking bookFlight(
            Long userId,
            Long flightId,
            List<Passenger> passengers) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new RuntimeException("Flight not found!"));

        if (passengers == null || passengers.isEmpty()) {
            throw new RuntimeException("At least one passenger is required!");
        }

        if (flight.getAvailableSeats() < passengers.size()) {
            throw new RuntimeException("Not enough available seats!");
        }

        BigDecimal totalAmount = flight.getPrice()
                .multiply(BigDecimal.valueOf(passengers.size()));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setTotalAmount(totalAmount);
        booking.setBookingStatus("CONFIRMED");

        Booking savedBooking = bookingRepository.save(booking);

        for (Passenger passenger : passengers) {
            passenger.setBooking(savedBooking);
            passengerRepository.save(passenger);
        }

        flight.setAvailableSeats(
                flight.getAvailableSeats() - passengers.size()
        );

        flightRepository.save(flight);

        return savedBooking;
    }

    // Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get booking by ID
    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found!"));
    }

    // Get bookings by user
    public List<Booking> getBookingsByUser(Long userId) {
        return bookingRepository.findByUser_UserId(userId);
    }

    // Get passengers by booking
    public List<Passenger> getPassengersByBooking(Long bookingId) {
        return passengerRepository.findByBooking_BookingId(bookingId);
    }

    // Cancel booking
    @Transactional
    public Booking cancelBooking(Long bookingId) {

        Booking booking = getBookingById(bookingId);

        if ("CANCELLED".equals(booking.getBookingStatus())) {
            throw new RuntimeException("Booking is already cancelled!");
        }

        List<Passenger> passengers =
                passengerRepository.findByBooking_BookingId(bookingId);

        Flight flight = booking.getFlight();

        flight.setAvailableSeats(
                flight.getAvailableSeats() + passengers.size()
        );

        flightRepository.save(flight);

        booking.setBookingStatus("CANCELLED");

        return bookingRepository.save(booking);
    }
}
