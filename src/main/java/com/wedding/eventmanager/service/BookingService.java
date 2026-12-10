package com.wedding.eventmanager.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.Booking;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.BookingRepository;
import com.wedding.eventmanager.repository.ChecklistTaskRepository;
import com.wedding.eventmanager.repository.GuestRepository;
import com.wedding.eventmanager.repository.PaymentRepository;
import com.wedding.eventmanager.repository.SeatingTableRepository;
import com.wedding.eventmanager.repository.UserRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class BookingService {

    private final BookingRepository bookings;
    private final UserRepository users;
    private final PaymentRepository payments;
    private final ChecklistTaskRepository tasks;
    private final SeatingTableRepository tables;
    private final GuestRepository guests;

    public BookingService(BookingRepository bookings, UserRepository users, PaymentRepository payments,
                          ChecklistTaskRepository tasks, SeatingTableRepository tables, GuestRepository guests) {
        this.bookings = bookings;
        this.users = users;
        this.payments = payments;
        this.tasks = tasks;
        this.tables = tables;
        this.guests = guests;
    }

    /** customerId is an optional filter (the customer portal only shows its own bookings). */
    @Transactional(readOnly = true)
    public List<Booking> findAll(String customerId) {
        List<Booking> result = new ArrayList<>(
                customerId == null || customerId.isBlank() ? bookings.findAll() : bookings.findByCustomerId(customerId));
        result.sort(IdUtil.byId(Booking::getId));
        return result;
    }

    @Transactional(readOnly = true)
    public Booking get(String id) {
        return bookings.findById(id).orElseThrow(() -> ApiException.notFound("Booking not found: " + id));
    }

    @Transactional
    public Booking create(Booking input) {
        var customer = users.findById(input.getCustomerId())
                .orElseThrow(() -> ApiException.badRequest("Customer not found: " + input.getCustomerId()));
        input.setId(IdUtil.next("BK", bookings.findAllIds()));
        input.setCreatedAt(LocalDate.now());
        if (input.getStatus() == null || input.getStatus().isBlank()) {
            input.setStatus("Pending");
        }
        if (input.getCustomerName() == null || input.getCustomerName().isBlank()) {
            input.setCustomerName(customer.getName());
        }
        if (input.getGuests() == null) {
            input.setGuests(0);
        }
        return bookings.save(input);
    }

    /** Partial update used for status changes (admin) and edits. Only present fields change. */
    @Transactional
    public Booking update(String id, Booking patch) {
        Booking booking = get(id);
        if (patch.getStatus() != null && !patch.getStatus().isBlank()) {
            booking.setStatus(patch.getStatus());
        }
        if (patch.getEventDate() != null) {
            booking.setEventDate(patch.getEventDate());
        }
        if (patch.getVenue() != null && !patch.getVenue().isBlank()) {
            booking.setVenue(patch.getVenue().trim());
        }
        if (patch.getGuests() != null) {
            booking.setGuests(patch.getGuests());
        }
        if (patch.getNotes() != null) {
            booking.setNotes(patch.getNotes());
        }
        if (patch.getCustomerName() != null && !patch.getCustomerName().isBlank()) {
            booking.setCustomerName(patch.getCustomerName());
        }
        if (patch.getItems() != null && !patch.getItems().isEmpty()) {
            booking.setItems(patch.getItems());
        }
        return bookings.save(booking);
    }

    /** Deleting a booking also removes its payments, checklist tasks, tables and guests. */
    @Transactional
    public void delete(String id) {
        if (!bookings.existsById(id)) {
            throw ApiException.notFound("Booking not found: " + id);
        }
        payments.deleteByBookingId(id);
        tasks.deleteByBookingId(id);
        guests.deleteByBookingId(id);
        tables.deleteByBookingId(id);
        bookings.deleteById(id);
    }
}
