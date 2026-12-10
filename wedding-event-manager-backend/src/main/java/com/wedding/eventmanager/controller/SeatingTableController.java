package com.wedding.eventmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.entity.SeatingTable;
import com.wedding.eventmanager.service.SeatingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tables")
public class SeatingTableController {

    private final SeatingService seating;

    public SeatingTableController(SeatingService seating) {
        this.seating = seating;
    }

    @GetMapping
    public List<SeatingTable> list(@RequestParam(required = false) String bookingId) {
        return seating.findTables(bookingId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SeatingTable create(@Valid @RequestBody SeatingTable table) {
        return seating.createTable(table);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        seating.deleteTable(id);
    }
}
