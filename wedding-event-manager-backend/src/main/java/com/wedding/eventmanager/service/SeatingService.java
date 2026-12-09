package com.wedding.eventmanager.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.Guest;
import com.wedding.eventmanager.entity.SeatingTable;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.BookingRepository;
import com.wedding.eventmanager.repository.GuestRepository;
import com.wedding.eventmanager.repository.SeatingTableRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class SeatingService {

    private final SeatingTableRepository tables;
    private final GuestRepository guests;
    private final BookingRepository bookings;

    public SeatingService(SeatingTableRepository tables, GuestRepository guests, BookingRepository bookings) {
        this.tables = tables;
        this.guests = guests;
        this.bookings = bookings;
    }

    // ---------------- tables ----------------

    @Transactional(readOnly = true)
    public List<SeatingTable> findTables(String bookingId) {
        List<SeatingTable> result = new ArrayList<>(
                bookingId == null || bookingId.isBlank() ? tables.findAll() : tables.findByBookingId(bookingId));
        result.sort(IdUtil.byId(SeatingTable::getId));
        return result;
    }

    @Transactional
    public SeatingTable createTable(SeatingTable input) {
        requireBooking(input.getBookingId());
        input.setId(IdUtil.next("TB", tables.findAllIds()));
        if (input.getCapacity() == null) {
            input.setCapacity(10);
        }
        return tables.save(input);
    }

    /** Removing a table keeps its guests but moves them back to "unseated" (tableId = null). */
    @Transactional
    public void deleteTable(String id) {
        if (!tables.existsById(id)) {
            throw ApiException.notFound("Table not found: " + id);
        }
        for (Guest guest : guests.findByTableId(id)) {
            guest.setTableId(null);
            guests.save(guest);
        }
        tables.deleteById(id);
    }

    // ---------------- guests ----------------

    @Transactional(readOnly = true)
    public List<Guest> findGuests(String bookingId) {
        List<Guest> result = new ArrayList<>(
                bookingId == null || bookingId.isBlank() ? guests.findAll() : guests.findByBookingId(bookingId));
        result.sort(IdUtil.byId(Guest::getId));
        return result;
    }

    @Transactional
    public Guest createGuest(Guest input) {
        requireBooking(input.getBookingId());
        input.setId(IdUtil.next("G", guests.findAllIds()));
        input.setTableId(blankToNull(input.getTableId()));
        if (input.getTableId() != null && !tables.existsById(input.getTableId())) {
            throw ApiException.badRequest("Table not found: " + input.getTableId());
        }
        return guests.save(input);
    }

    /** tableId null / blank means "unseated". */
    @Transactional
    public Guest assignGuest(String guestId, String tableId) {
        Guest guest = guests.findById(guestId).orElseThrow(() -> ApiException.notFound("Guest not found: " + guestId));
        String target = blankToNull(tableId);
        if (target != null) {
            SeatingTable table = tables.findById(target)
                    .orElseThrow(() -> ApiException.badRequest("Table not found: " + target));
            if (!table.getBookingId().equals(guest.getBookingId())) {
                throw ApiException.badRequest("This table belongs to a different booking");
            }
        }
        guest.setTableId(target);
        return guests.save(guest);
    }

    @Transactional
    public void deleteGuest(String id) {
        if (!guests.existsById(id)) {
            throw ApiException.notFound("Guest not found: " + id);
        }
        guests.deleteById(id);
    }

    private void requireBooking(String bookingId) {
        if (!bookings.existsById(bookingId)) {
            throw ApiException.badRequest("Booking not found: " + bookingId);
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
