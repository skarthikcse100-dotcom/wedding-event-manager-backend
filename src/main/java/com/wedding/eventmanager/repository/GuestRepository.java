package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.Guest;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GuestRepository extends JpaRepository<Guest, String> {

    @Query("select e.id from Guest e")
    List<String> findAllIds();

    List<Guest> findByBookingId(String bookingId);

    List<Guest> findByTableId(String tableId);

    void deleteByBookingId(String bookingId);

}
