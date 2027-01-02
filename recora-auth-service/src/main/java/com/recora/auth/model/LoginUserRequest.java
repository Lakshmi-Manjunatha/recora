package com.recora.auth.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginUserRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "invalid email address")
        @Size(max = 254, message = "email is too long")
        String email,

        @NotBlank(message = "password is required")
        @Size(max = 128, message = "Password is too long")
        String password) {
}
