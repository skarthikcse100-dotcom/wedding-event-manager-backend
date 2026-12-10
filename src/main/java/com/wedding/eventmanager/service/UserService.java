package com.wedding.eventmanager.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.wedding.eventmanager.entity.User;
import com.wedding.eventmanager.exception.ApiException;
import com.wedding.eventmanager.repository.UserRepository;
import com.wedding.eventmanager.util.IdUtil;

@Service
public class UserService {

    public static final Set<String> ROLES = Set.of("customer", "admin", "vendor", "staff");
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        List<User> all = new ArrayList<>(users.findAll());
        all.sort(IdUtil.byId(User::getId));
        return all;
    }

    @Transactional(readOnly = true)
    public User get(String id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("User not found: " + id));
    }

    /** Used by the admin "Add user" form. */
    @Transactional
    public User create(User input) {
        String role = normalizeRole(input.getRole());
        String email = normalizeEmail(input.getEmail());

        if (!email.isEmpty() && users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account already uses this email.");
        }
        validatePassword(input.getPassword());

        String username = blankToNull(input.getUsername());
        if (username == null && (role.equals("admin") || role.equals("staff"))) {
            // admin / staff sign in with a username, so give them one when the form did not send it
            username = !email.isEmpty() ? email.substring(0, email.indexOf('@') > 0 ? email.indexOf('@') : email.length())
                    : input.getName().trim();
        }
        if (username != null && (role.equals("admin") || role.equals("staff"))
                && users.existsByRoleIgnoreCaseAndUsernameIgnoreCase(role, username)) {
            throw ApiException.conflict("An account already uses this username.");
        }

        input.setId(IdUtil.next("U", users.findAllIds()));
        input.setRole(role);
        input.setEmail(email);
        input.setUsername(username);
        input.setName(input.getName().trim());
        input.setPassword(encoder.encode(input.getPassword()));
        input.setCreatedAt(LocalDate.now());
        return users.save(input);
    }

    /** Partial update: only the fields that are present in the request are changed. */
    @Transactional
    public User update(String id, User patch) {
        User user = get(id);
        if (patch.getName() != null && !patch.getName().isBlank()) {
            user.setName(patch.getName().trim());
        }
        if (patch.getEmail() != null && !patch.getEmail().isBlank()) {
            String email = normalizeEmail(patch.getEmail());
            users.findFirstByEmailIgnoreCase(email).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw ApiException.conflict("An account already uses this email.");
                }
            });
            user.setEmail(email);
        }
        if (patch.getUsername() != null) {
            user.setUsername(blankToNull(patch.getUsername()));
        }
        if (patch.getPhone() != null) {
            user.setPhone(patch.getPhone().trim());
        }
        if (patch.getPlace() != null) {
            user.setPlace(patch.getPlace().trim());
        }
        if (patch.getVendorId() != null) {
            user.setVendorId(blankToNull(patch.getVendorId()));
        }
        if (patch.getRole() != null && !patch.getRole().isBlank()) {
            user.setRole(normalizeRole(patch.getRole()));
        }
        if (patch.getPassword() != null && !patch.getPassword().isBlank()) {
            validatePassword(patch.getPassword());
            user.setPassword(encoder.encode(patch.getPassword()));
        }
        return users.save(user);
    }

    @Transactional
    public void delete(String id) {
        if (!users.existsById(id)) {
            throw ApiException.notFound("User not found: " + id);
        }
        users.deleteById(id);
    }

    // ---- helpers ----

    private String normalizeRole(String role) {
        String value = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        if (!ROLES.contains(value)) {
            throw ApiException.badRequest("Role must be one of: customer, admin, vendor, staff");
        }
        return value;
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw ApiException.badRequest("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
