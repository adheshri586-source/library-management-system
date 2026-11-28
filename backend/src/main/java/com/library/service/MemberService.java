package com.library.service;

import com.library.dto.MemberDtos.*;
import com.library.entity.FineStatus;
import com.library.entity.LoanStatus;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.FineRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class MemberService {

    private final UserRepository userRepository;
    private final LoanRepository loanRepository;
    private final FineRepository fineRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(UserRepository userRepository,
                         LoanRepository loanRepository,
                         FineRepository fineRepository,
                         PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.fineRepository = fineRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<UserDto> searchUsers(Role role, String search, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        return userRepository.searchUsers(role, normalized, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public UserDto getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        return toDto(user);
    }

    @Transactional
    public UserDto createUser(CreateUserRequest request, Role callerRole) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessRuleException("Email already registered: " + email);
        }
        Role targetRole = request.role() != null ? request.role() : Role.STUDENT;
        if (targetRole.isStaff() && callerRole != Role.ADMIN) {
            throw new BusinessRuleException("Only administrators can create librarian or admin accounts.");
        }

        User u = new User();
        u.setFullName(request.fullName().trim());
        u.setFatherName(request.fatherName());
        u.setEnrollmentNumber(request.enrollmentNumber());
        u.setGender(request.gender());
        u.setDepartment(request.department());
        u.setCourse(request.course());
        u.setYear(request.year());
        u.setSemester(request.semester());
        u.setState(request.state());
        u.setDistrict(request.district());
        u.setAadhaarId(request.aadhaarId());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(request.password()));
        u.setRole(targetRole);
        u.setPhone(request.phone());
        u.setAddress(request.address());
        String prefix = targetRole == Role.LIBRARIAN ? "LIB-" : (targetRole == Role.ADMIN ? "ADM-" : (targetRole == Role.FACULTY ? "FAC-" : "STU-"));
        u.setMembershipCode(prefix + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        u.setActive(true);
        return toDto(userRepository.save(u));
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest request, boolean canToggleActive) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        u.setFullName(request.fullName().trim());
        if (request.fatherName() != null) u.setFatherName(request.fatherName());
        if (request.enrollmentNumber() != null) u.setEnrollmentNumber(request.enrollmentNumber());
        if (request.gender() != null) u.setGender(request.gender());
        if (request.department() != null) u.setDepartment(request.department());
        if (request.course() != null) u.setCourse(request.course());
        if (request.year() != null) u.setYear(request.year());
        if (request.semester() != null) u.setSemester(request.semester());
        if (request.state() != null) u.setState(request.state());
        if (request.district() != null) u.setDistrict(request.district());
        if (request.aadhaarId() != null) u.setAadhaarId(request.aadhaarId());
        u.setPhone(request.phone());
        u.setAddress(request.address());
        if (canToggleActive && request.active() != null) {
            u.setActive(request.active());
        }
        return toDto(userRepository.save(u));
    }

    private UserDto toDto(User u) {
        long activeLoans = loanRepository.countByMemberIdAndStatusIn(
                u.getId(), List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE));
        BigDecimal unpaidFines = fineRepository.sumAmountByMemberAndStatus(u.getId(), FineStatus.UNPAID);
        return new UserDto(
                u.getId(),
                u.getFullName(),
                u.getFatherName(),
                u.getEnrollmentNumber(),
                u.getGender(),
                u.getDepartment(),
                u.getCourse(),
                u.getYear(),
                u.getSemester(),
                u.getState(),
                u.getDistrict(),
                u.getAadhaarId(),
                u.getEmail(),
                u.getRole(),
                u.getPhone(),
                u.getAddress(),
                u.getMembershipCode(),
                u.isActive(),
                u.getCreatedAt(),
                activeLoans,
                unpaidFines != null ? unpaidFines : BigDecimal.ZERO
        );
    }
}
