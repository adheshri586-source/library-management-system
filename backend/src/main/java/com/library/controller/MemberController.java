package com.library.controller;

import com.library.dto.MemberDtos.*;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<Page<UserDto>> list(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(memberService.searchUsers(role, search, PageRequest.of(page, size, Sort.by("fullName").ascending())));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<UserDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(memberService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserRequest request,
                                          @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(memberService.createUser(request, caller.getRole()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<UserDto> update(@PathVariable Long id,
                                          @Valid @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(memberService.updateUser(id, request, true));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserDto> updateOwnProfile(@Valid @RequestBody UpdateUserRequest request,
                                                    @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(memberService.updateUser(caller.getId(), request, false));
    }
}
