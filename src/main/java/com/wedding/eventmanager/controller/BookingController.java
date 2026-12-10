package com.wedding.eventmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.Booking;
import com.wedding.eventmanager.service.BookingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    /** GET /api/bookings (all) or GET /api/bookings?customerId=U-001 (one customer). */
    @GetMapping
    public List<Booking> list(@RequestParam(required = false) String customerId) {
        return bookings.findAll(customerId);
    }

    @GetMapping("/{id}")
    public Booking get(@PathVariable String id) {
        return bookings.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Booking create(@Valid @RequestBody Booking booking) {
        return bookings.create(booking);
    }

    /** Partial update, e.g. { "status": "Confirmed" } from the admin booking table. */
    @PutMapping("/{id}")
    public Booking update(@PathVariable String id, @RequestBody Booking patch) {
        return bookings.update(id, patch);
    }

    @PatchMapping("/{id}")
    public Booking patch(@PathVariable String id, @RequestBody Booking patch) {
        return bookings.update(id, patch);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        bookings.delete(id);
    }
}
