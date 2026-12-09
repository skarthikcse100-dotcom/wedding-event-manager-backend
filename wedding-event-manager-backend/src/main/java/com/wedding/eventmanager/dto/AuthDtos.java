package com.wedding.eventmanager.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request bodies for the /api/auth endpoints. Field names match what the React forms collect.
 */
public final class AuthDtos {

    private AuthDtos() {
    }

    /** Customer / vendor sign-in (email + password). role is the portal the user selected. */
    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password,
            String role) {
    }

    /** Admin and staff sign-in (username + password). */
    public record UsernameLoginRequest(
            @NotBlank(message = "Username is required") String username,
            @NotBlank(message = "Password is required") String password) {
    }

    /** Customer sign-in after the (demo) OTP step in the React app was verified. */
    public record CustomerEmailRequest(
            @NotBlank(message = "Email is required") String email) {
    }

    public record RegisterCustomerRequest(
            @NotBlank(message = "Name is required") String name,
            @NotBlank(message = "Email is required") String email,
            String phone,
            String place) {
    }

    public record RegisterVendorRequest(
            @NotBlank(message = "Business name is required") String name,
            @NotBlank(message = "Category is required") String category,
            @NotBlank(message = "Email is required") String email,
            String phone,
            String place,
            @NotBlank(message = "Password is required") String password) {
    }

    public record RegisterStaffRequest(
            @NotBlank(message = "Staff name is required") String username,
            @NotBlank(message = "Password is required") String password) {
    }
}
