package com.library.dto;

import com.library.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public final class MemberDtos {
    private MemberDtos() {}

    public record UserDto(
            Long id,
            String fullName,
            String fatherName,
            String enrollmentNumber,
            String gender,
            String department,
            String course,
            String year,
            String semester,
            String state,
            String district,
            String aadhaarId,
            String email,
            Role role,
            String phone,
            String address,
            String membershipCode,
            boolean active,
            Instant createdAt,
            long activeLoansCount,
            BigDecimal unpaidFinesTotal
    ) {}

    public record CreateUserRequest(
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
            @NotBlank(message = "Password is required") @Size(min = 6, max = 100) String password,
            Role role,
            @Size(max = 30) String phone,
            @Size(max = 255) String address
    ) {}

    public record UpdateUserRequest(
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
            @Size(max = 30) String phone,
            @Size(max = 255) String address,
            Boolean active
    ) {}
}
