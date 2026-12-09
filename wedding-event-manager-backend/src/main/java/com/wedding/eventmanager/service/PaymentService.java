package com.wedding.eventmanager.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.Payment;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.BookingRepository;
import com.wedding.eventmanager.repository.PaymentRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class PaymentService {

    private final PaymentRepository payments;
    private final BookingRepository bookings;

    public PaymentService(PaymentRepository payments, BookingRepository bookings) {
        this.payments = payments;
        this.bookings = bookings;
    }

    @Transactional(readOnly = true)
    public List<Payment> findAll(String bookingId) {
        List<Payment> result = new ArrayList<>(
                bookingId == null || bookingId.isBlank() ? payments.findAll() : payments.findByBookingId(bookingId));
        result.sort(IdUtil.byId(Payment::getId));
        return result;
    }

    @Transactional
    public Payment create(Payment input) {
        if (!bookings.existsById(input.getBookingId())) {
            throw ApiException.badRequest("Booking not found: " + input.getBookingId());
        }
        if (input.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw ApiException.badRequest("Amount must be greater than zero");
        }
        input.setId(IdUtil.next("PAY", payments.findAllIds()));
        return payments.save(input);
    }

    @Transactional
    public void delete(String id) {
        if (!payments.existsById(id)) {
            throw ApiException.notFound("Payment not found: " + id);
        }
        payments.deleteById(id);
    }
}
