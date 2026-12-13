
package com.airline.reservation.repository;

import com.airline.reservation.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBooking_BookingId(Long bookingId);

    List<Payment> findByPaymentStatus(String paymentStatus);
}
