
package com.airline.reservation.repository;

import com.airline.reservation.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser_UserId(Long userId);

    List<Booking> findByFlight_FlightId(Long flightId);

    List<Booking> findByBookingStatus(String bookingStatus);
}
