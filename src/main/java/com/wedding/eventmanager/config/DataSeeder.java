package com.wedding.eventmanager.config;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.Booking;
import com.wedding.eventmanager.entity.BookingItem;
import com.wedding.eventmanager.entity.ChecklistTask;
import com.wedding.eventmanager.entity.Guest;
import com.wedding.eventmanager.entity.Payment;
import com.wedding.eventmanager.entity.SeatingTable;
import com.wedding.eventmanager.entity.ServiceOffering;
import com.wedding.eventmanager.entity.User;
import com.wedding.eventmanager.entity.Vendor;
import com.wedding.eventmanager.repository.BookingRepository;
import com.wedding.eventmanager.repository.ChecklistTaskRepository;
import com.wedding.eventmanager.repository.GuestRepository;
import com.wedding.eventmanager.repository.PaymentRepository;
import com.wedding.eventmanager.repository.SeatingTableRepository;
import com.wedding.eventmanager.repository.ServiceOfferingRepository;
import com.wedding.eventmanager.repository.UserRepository;
import com.wedding.eventmanager.repository.VendorRepository;

/**
 * Loads the same demo data as seed.js of the React app, but only into an empty database.
 * Turn it off with app.seed.enabled=false.
 *
 * Demo logins:
 *   admin    -> username admin, password admin@123
 *   customer -> customer@demo.com (OTP flow) or password demo123
 *   vendor   -> vendor@demo.com / demo123
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final VendorRepository vendors;
    private final ServiceOfferingRepository services;
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final ChecklistTaskRepository tasks;
    private final SeatingTableRepository tables;
    private final GuestRepository guests;
    private final PasswordEncoder encoder;

    public DataSeeder(UserRepository users, VendorRepository vendors, ServiceOfferingRepository services,
                      BookingRepository bookings, PaymentRepository payments, ChecklistTaskRepository tasks,
                      SeatingTableRepository tables, GuestRepository guests, PasswordEncoder encoder) {
        this.users = users;
        this.vendors = vendors;
        this.services = services;
        this.bookings = bookings;
        this.payments = payments;
        this.tasks = tasks;
        this.tables = tables;
        this.guests = guests;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() > 0 || vendors.count() > 0) {
            return;
        }

        LocalDate today = LocalDate.now();

        users.save(user("U-001", "Aarav Sharma", null, "customer@demo.com", "demo123", "customer", null, "9876543210", today));
        users.save(user("U-002", "Priya Admin", "admin", "admin@demo.com", "admin@123", "admin", null, "9876543211", today));
        users.save(user("U-003", "Bloom Decor", null, "vendor@demo.com", "demo123", "vendor", "V-001", "9876543212", today));

        vendors.save(vendor("V-001", "Bloom Decor Studio", "Decor", "bloom@wedding.app", "9000000001"));
        vendors.save(vendor("V-002", "Spice Route Caterers", "Catering", "spice@wedding.app", "9000000002"));
        vendors.save(vendor("V-003", "Lens & Light Media", "Photography", "lens@wedding.app", "9000000003"));
        vendors.save(vendor("V-004", "SecureVision CCTV", "CCTV", "secure@wedding.app", "9000000004"));
        vendors.save(vendor("V-005", "Paper & Petal Invites", "Invitations", "paper@wedding.app", "9000000005"));

        services.save(service("SVC-001", "V-001", "Royal Floral Stage Decor", "Decor", 85000, "package", "Mandap, stage, entrance and floral styling."));
        services.save(service("SVC-002", "V-001", "Pastel Reception Decor", "Decor", 62000, "package", "Reception stage, backdrop and table decor."));
        services.save(service("SVC-003", "V-002", "Premium Veg Catering", "Catering", 1250, "per plate", "Welcome drinks, 12 items, dessert counter."));
        services.save(service("SVC-004", "V-002", "Live Food Counters", "Catering", 45000, "package", "Chaat, pasta, grill and dessert counters."));
        services.save(service("SVC-005", "V-003", "Cinematic Wedding Film", "Photography", 95000, "package", "Two-day coverage, teaser and highlight film."));
        services.save(service("SVC-006", "V-003", "Traditional Photography", "Photography", 55000, "package", "Two photographers and edited album."));
        services.save(service("SVC-007", "V-004", "4K CCTV Coverage", "CCTV", 28000, "package", "Eight cameras, DVR and event-day operator."));
        services.save(service("SVC-008", "V-004", "Drone Surveillance Add-on", "CCTV", 18000, "package", "Aerial coverage for outdoor ceremonies."));
        services.save(service("SVC-009", "V-005", "Letterpress Invitation Set", "Invitations", 180, "per card", "Premium textured card with envelope."));
        services.save(service("SVC-010", "V-005", "Digital Invitation Website", "Invitations", 12000, "package", "RSVP page, gallery and event details."));

        Booking booking = new Booking();
        booking.setId("BK-1001");
        booking.setCustomerId("U-001");
        booking.setCustomerName("Aarav Sharma");
        booking.setEventDate(LocalDate.parse("2026-12-18"));
        booking.setVenue("The Grand Palace, Mumbai");
        booking.setGuests(250);
        booking.setStatus("Confirmed");
        booking.setCreatedAt(LocalDate.parse("2026-11-01"));
        booking.setItems(List.of(
                item("SVC-001", "Royal Floral Stage Decor", "Decor", 85000, 1),
                item("SVC-003", "Premium Veg Catering", "Catering", 1250, 250)));
        bookings.save(booking);

        payments.save(payment("PAY-2001", "BK-1001", "2026-11-02", "Advance", "UPI", 50000, "Booking advance"));
        payments.save(payment("PAY-2002", "BK-1001", "2026-11-08", "Vendor Payment", "Bank Transfer", 35000, "Decor vendor advance"));

        tasks.save(task("T-001", "BK-1001", "Finalize guest list", "2026-11-20", true));
        tasks.save(task("T-002", "BK-1001", "Confirm caterer menu tasting", "2026-11-25", false));
        tasks.save(task("T-003", "BK-1001", "Send digital invitations", "2026-12-01", false));

        tables.save(table("TB-001", "BK-1001", "Family Table 1", 10));
        tables.save(table("TB-002", "BK-1001", "Friends Table 1", 10));

        guests.save(guest("G-001", "BK-1001", "Rahul Sharma", "TB-001"));
        guests.save(guest("G-002", "BK-1001", "Ananya Sharma", "TB-001"));
        guests.save(guest("G-003", "BK-1001", "Karan Mehta", "TB-002"));

        log.info("Demo data loaded (admin / admin@123, customer@demo.com, vendor@demo.com / demo123)");
    }

    // ---------------- small builders ----------------

    private User user(String id, String name, String username, String email, String password, String role,
                      String vendorId, String phone, LocalDate createdAt) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setRole(role);
        user.setVendorId(vendorId);
        user.setPhone(phone);
        user.setCreatedAt(createdAt);
        return user;
    }

    private Vendor vendor(String id, String name, String category, String email, String phone) {
        Vendor vendor = new Vendor();
        vendor.setId(id);
        vendor.setName(name);
        vendor.setCategory(category);
        vendor.setEmail(email);
        vendor.setPhone(phone);
        vendor.setStatus("Active");
        return vendor;
    }

    private ServiceOffering service(String id, String vendorId, String name, String category, int price,
                                    String unit, String description) {
        ServiceOffering service = new ServiceOffering();
        service.setId(id);
        service.setVendorId(vendorId);
        service.setName(name);
        service.setCategory(category);
        service.setPrice(BigDecimal.valueOf(price));
        service.setUnit(unit);
        service.setDescription(description);
        return service;
    }

    private BookingItem item(String serviceId, String name, String category, int price, int quantity) {
        BookingItem item = new BookingItem();
        item.setServiceId(serviceId);
        item.setName(name);
        item.setCategory(category);
        item.setPrice(BigDecimal.valueOf(price));
        item.setQuantity(quantity);
        return item;
    }

    private Payment payment(String id, String bookingId, String date, String type, String method, int amount, String note) {
        Payment payment = new Payment();
        payment.setId(id);
        payment.setBookingId(bookingId);
        payment.setDate(LocalDate.parse(date));
        payment.setType(type);
        payment.setMethod(method);
        payment.setAmount(BigDecimal.valueOf(amount));
        payment.setNote(note);
        return payment;
    }

    private ChecklistTask task(String id, String bookingId, String title, String dueDate, boolean done) {
        ChecklistTask task = new ChecklistTask();
        task.setId(id);
        task.setBookingId(bookingId);
        task.setTitle(title);
        task.assignDueDate(LocalDate.parse(dueDate));
        task.setDone(done);
        return task;
    }

    private SeatingTable table(String id, String bookingId, String name, int capacity) {
        SeatingTable table = new SeatingTable();
        table.setId(id);
        table.setBookingId(bookingId);
        table.setName(name);
        table.setCapacity(capacity);
        return table;
    }

    private Guest guest(String id, String bookingId, String name, String tableId) {
        Guest guest = new Guest();
        guest.setId(id);
        guest.setBookingId(bookingId);
        guest.setName(name);
        guest.setTableId(tableId);
        return guest;
    }
}
