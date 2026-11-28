package com.library.dto;

import com.library.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
            @NotBlank(message = "Password is required") String password
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Full name is required") @Size(max = 120) String fullName,
            @Size(max = 120) String fatherName,
            @Size(max = 60) String enrollmentNumber,
            @Size(max = 20) String gender,
            @Size(max = 100) String department,
            @Size(max = 100) String course,
            @Size(max = 30) String year,
            @Size(max = 30) String semester,
            @Size(max = 100) String state,
            @Size(max = 100) String district,
            @Size(max = 30) String aadhaarId,
            @NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email,
            @NotBlank(message = "Password is required") @Size(min = 6, max = 100, message = "Password must be at least 6 characters") String password,
            @Size(max = 30) String phone,
            @Size(max = 255) String address,
            Role role
    ) {}

    public record AuthResponse(
            String token,
            Long userId,
            String fullName,
            String email,
            Role role,
            String membershipCode
    ) {}
}
