package com.wedding.eventmanager.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wedding.eventmanager.dto.AuthDtos.CustomerEmailRequest;
import com.wedding.eventmanager.dto.AuthDtos.LoginRequest;
import com.wedding.eventmanager.dto.AuthDtos.RegisterCustomerRequest;
import com.wedding.eventmanager.dto.AuthDtos.RegisterStaffRequest;
import com.wedding.eventmanager.dto.AuthDtos.RegisterVendorRequest;
import com.wedding.eventmanager.dto.AuthDtos.UsernameLoginRequest;
import com.wedding.eventmanager.entity.User;
import com.wedding.eventmanager.service.AuthService;

import jakarta.validation.Valid;

/**
 * Login / registration for all four portals. Responses are the user object (password never included),
 * which the React app stores as currentUser.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /** Customer / vendor portal: email + password (+ selected role). */
    @PostMapping("/login")
    public User login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request);
    }

    @PostMapping("/login/staff")
    public User loginStaff(@Valid @RequestBody UsernameLoginRequest request) {
        return auth.loginStaff(request);
    }

    @PostMapping("/login/admin")
    public User loginAdmin(@Valid @RequestBody UsernameLoginRequest request) {
        return auth.loginAdmin(request);
    }

    /** Customer portal after the demo OTP was verified in the browser. */
    @PostMapping("/login/customer")
    public User loginCustomer(@Valid @RequestBody CustomerEmailRequest request) {
        return auth.loginCustomer(request.email());
    }

    /** 200 with the user when the email exists, 404 when it does not (customer OTP step). */
    @GetMapping("/lookup")
    public User lookup(@RequestParam String email) {
        return auth.findByEmail(email);
    }

    @PostMapping("/register/customer")
    @ResponseStatus(HttpStatus.CREATED)
    public User registerCustomer(@Valid @RequestBody RegisterCustomerRequest request) {
        return auth.registerCustomer(request);
    }

    @PostMapping("/register/vendor")
    @ResponseStatus(HttpStatus.CREATED)
    public User registerVendor(@Valid @RequestBody RegisterVendorRequest request) {
        return auth.registerVendor(request);
    }

    @PostMapping("/register/staff")
    @ResponseStatus(HttpStatus.CREATED)
    public User registerStaff(@Valid @RequestBody RegisterStaffRequest request) {
        return auth.registerStaff(request);
    }
}
