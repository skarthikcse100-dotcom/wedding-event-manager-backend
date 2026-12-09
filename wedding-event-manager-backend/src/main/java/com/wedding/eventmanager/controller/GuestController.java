package com.wedding.eventmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.Guest;
import com.wedding.eventmanager.service.SeatingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/guests")
public class GuestController {

    /** Body of PATCH /api/guests/{id}/assign. An empty or missing tableId un-seats the guest. */
    public record AssignRequest(String tableId) {
    }

    private final SeatingService seating;

    public GuestController(SeatingService seating) {
        this.seating = seating;
    }

    @GetMapping
    public List<Guest> list(@RequestParam(required = false) String bookingId) {
        return seating.findGuests(bookingId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Guest create(@Valid @RequestBody Guest guest) {
        return seating.createGuest(guest);
    }

    /** Seats the guest at a table (assignGuest in React). */
    @PatchMapping("/{id}/assign")
    public Guest assign(@PathVariable String id, @RequestBody AssignRequest request) {
        return seating.assignGuest(id, request.tableId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        seating.deleteGuest(id);
    }
}
