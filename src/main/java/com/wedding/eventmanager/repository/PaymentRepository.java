package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.Payment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PaymentRepository extends JpaRepository<Payment, String> {

    @Query("select e.id from Payment e")
    List<String> findAllIds();

    List<Payment> findByBookingId(String bookingId);

    void deleteByBookingId(String bookingId);

}
