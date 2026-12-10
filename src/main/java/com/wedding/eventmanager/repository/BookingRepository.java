package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.Booking;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookingRepository extends JpaRepository<Booking, String> {

    @Query("select e.id from Booking e")
    List<String> findAllIds();

    List<Booking> findByCustomerId(String customerId);

}
