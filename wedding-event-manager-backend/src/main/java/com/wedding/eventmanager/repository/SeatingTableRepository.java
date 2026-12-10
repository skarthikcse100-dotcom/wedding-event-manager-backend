package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.SeatingTable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SeatingTableRepository extends JpaRepository<SeatingTable, String> {

    @Query("select e.id from SeatingTable e")
    List<String> findAllIds();

    List<SeatingTable> findByBookingId(String bookingId);

    void deleteByBookingId(String bookingId);

}
