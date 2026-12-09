package com.wedding.eventmanager.repository;

import com.wedding.eventmanager.entity.ChecklistTask;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ChecklistTaskRepository extends JpaRepository<ChecklistTask, String> {

    @Query("select e.id from ChecklistTask e")
    List<String> findAllIds();

    List<ChecklistTask> findByBookingId(String bookingId);

    void deleteByBookingId(String bookingId);

}
