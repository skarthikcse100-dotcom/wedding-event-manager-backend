package com.wedding.eventmanager.service;

import java.time.LocalDate;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.dto.AuthDtos.LoginRequest;
import com.wedding.eventmanager.dto.AuthDtos.RegisterCustomerRequest;
import com.wedding.eventmanager.dto.AuthDtos.RegisterStaffRequest;
import com.wedding.eventmanager.dto.AuthDtos.RegisterVendorRequest;
import com.wedding.eventmanager.dto.AuthDtos.UsernameLoginRequest;
import com.wedding.eventmanager.entity.User;
import com.wedding.eventmanager.entity.Vendor;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.UserRepository;
import com.wedding.eventmanager.repository.VendorRepository;
import com.wedding.eventmanager.util.IdUtil;

/**
 * Same rules as login / loginAdmin / loginStaff / registerCustomer / registerVendor / registerStaff
 * in the React AppContext.
 */
@Service
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository users;
    private final VendorRepository vendors;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, VendorRepository vendors, PasswordEncoder encoder) {
        this.users = users;
        this.vendors = vendors;
        this.encoder = encoder;
    }

    // ---------------- sign in ----------------

    @Transactional(readOnly = true)
    public User login(LoginRequest request) {
        String email = request.email().trim();
        User user = email.isEmpty() ? null : users.findFirstByEmailIgnoreCase(email).orElse(null);
        boolean roleOk = request.role() == null || request.role().isBlank()
                || (user != null && request.role().equalsIgnoreCase(user.getRole()));
        if (user == null || "admin".equals(user.getRole()) || !roleOk || !passwordMatches(request.password(), user)) {
            throw ApiException.unauthorized("Invalid email or password for this portal");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User loginStaff(UsernameLoginRequest request) {
        User user = users.findFirstByRoleIgnoreCaseAndUsernameIgnoreCase("staff", request.username().trim()).orElse(null);
        if (user == null || !passwordMatches(request.password(), user)) {
            throw ApiException.unauthorized("Invalid staff name or password");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public User loginAdmin(UsernameLoginRequest request) {
        User user = users.findFirstByRoleIgnoreCaseAndUsernameIgnoreCase("admin", request.username().trim()).orElse(null);
        if (user == null || !passwordMatches(request.password(), user)) {
            throw ApiException.unauthorized("Invalid admin username or password");
        }
        return user;
    }

    /** Returns the user that owns this email, if any (used by the customer OTP step). */
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return users.findFirstByEmailIgnoreCase(normalize(email))
                .orElseThrow(() -> ApiException.notFound("No account found for this email"));
    }

    /**
     * Customer sign-in after the demo OTP was verified in the React app.
     * Rejects emails that belong to another portal, like the React form does.
     */
    @Transactional(readOnly = true)
    public User loginCustomer(String email) {
        User user = findByEmail(email);
        if (!"customer".equals(user.getRole())) {
            throw ApiException.badRequest("This email belongs to another portal. Choose the matching role to sign in.");
        }
        return user;
    }

    // ---------------- registration ----------------

    @Transactional
    public User registerCustomer(RegisterCustomerRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account already uses this email. Please verify it or sign in.");
        }
        User user = new User();
        user.setId(IdUtil.next("U", users.findAllIds()));
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(trim(request.phone()));
        user.setPlace(trim(request.place()));
        user.setRole("customer");
        user.setCreatedAt(LocalDate.now());
        return users.save(user);
    }

    @Transactional
    public User registerVendor(RegisterVendorRequest request) {
        String email = normalize(request.email());
        requirePassword(request.password());
        if (users.existsByEmailIgnoreCase(email) || vendors.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account already uses this email. Please sign in instead.");
        }

        Vendor vendor = new Vendor();
        vendor.setId(IdUtil.next("V", vendors.findAllIds()));
        vendor.setName(request.name().trim());
        vendor.setCategory(request.category());
        vendor.setEmail(email);
        vendor.setPhone(trim(request.phone()));
        vendor.setPlace(trim(request.place()));
        vendor.setStatus("Active");
        vendors.save(vendor);

        User user = new User();
        user.setId(IdUtil.next("U", users.findAllIds()));
        user.setName(vendor.getName());
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        user.setRole("vendor");
        user.setVendorId(vendor.getId());
        user.setPhone(vendor.getPhone());
        user.setPlace(vendor.getPlace());
        user.setCreatedAt(LocalDate.now());
        return users.save(user);
    }

    @Transactional
    public User registerStaff(RegisterStaffRequest request) {
        String username = request.username().trim();
        requirePassword(request.password());
        if (users.existsByRoleIgnoreCaseAndUsernameIgnoreCase("staff", username)) {
            throw ApiException.conflict("A staff account already uses this name. Please sign in instead.");
        }
        User user = new User();
        user.setId(IdUtil.next("U", users.findAllIds()));
        user.setName(username);
        user.setUsername(username);
        user.setEmail("");
        user.setPassword(encoder.encode(request.password()));
        user.setRole("staff");
        user.setCreatedAt(LocalDate.now());
        return users.save(user);
    }

    // ---------------- helpers ----------------

    private boolean passwordMatches(String raw, User user) {
        return raw != null && user.getPassword() != null && encoder.matches(raw, user.getPassword());
    }

    private void requirePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw ApiException.badRequest("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
