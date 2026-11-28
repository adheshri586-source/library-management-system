package com.library.service;

import com.library.config.JwtService;
import com.library.dto.AuthDtos.*;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.exception.BusinessRuleException;
import com.library.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!user.isActive()) {
            throw new BusinessRuleException("Your account is deactivated. Please contact the library.");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.getMembershipCode());
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessRuleException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setFatherName(request.fatherName());
        user.setEnrollmentNumber(request.enrollmentNumber());
        user.setGender(request.gender());
        user.setDepartment(request.department());
        user.setCourse(request.course());
        user.setYear(request.year());
        user.setSemester(request.semester());
        user.setState(request.state());
        user.setDistrict(request.district());
        user.setAadhaarId(request.aadhaarId());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        Role userRole = request.role() != null ? request.role() : Role.STUDENT;
        if (userRole.isStaff()) {
            userRole = Role.STUDENT; // prevent self-registering as admin/librarian
        }
        user.setRole(userRole);
        user.setPhone(request.phone());
        user.setAddress(request.address());

        String prefix = userRole == Role.FACULTY ? "FAC-" : "STU-";
        user.setMembershipCode(prefix + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        user.setActive(true);

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);
        return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole(), saved.getMembershipCode());
    }
}
