package com.wedding.eventmanager.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.ChecklistTask;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.BookingRepository;
import com.wedding.eventmanager.repository.ChecklistTaskRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class TaskService {

    private final ChecklistTaskRepository tasks;
    private final BookingRepository bookings;

    public TaskService(ChecklistTaskRepository tasks, BookingRepository bookings) {
        this.tasks = tasks;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<ChecklistTask> findAll(String bookingId) {
        List<ChecklistTask> result = new ArrayList<>(
                bookingId == null || bookingId.isBlank() ? tasks.findAll() : tasks.findByBookingId(bookingId));
        result.sort(IdUtil.byId(ChecklistTask::getId));
        return result;
    }

    @Transactional
    public ChecklistTask create(ChecklistTask input) {
        if (!bookings.existsById(input.getBookingId())) {
            throw ApiException.badRequest("Booking not found: " + input.getBookingId());
        }
        input.setId(IdUtil.next("T", tasks.findAllIds()));
        input.setDone(false);
        return tasks.save(input);
    }

    @Transactional
    public ChecklistTask toggle(String id) {
        ChecklistTask task = tasks.findById(id).orElseThrow(() -> ApiException.notFound("Task not found: " + id));
        task.setDone(!task.isDone());
        return tasks.save(task);
    }

    @Transactional
    public void delete(String id) {
        if (!tasks.existsById(id)) {
            throw ApiException.notFound("Task not found: " + id);
        }
        tasks.deleteById(id);
    }
}
