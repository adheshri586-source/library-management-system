package com.library.controller;

import com.library.dto.ReservationDtos.*;
import com.library.entity.ReservationStatus;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public ResponseEntity<Page<ReservationDto>> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User caller) {
        Long effectiveMemberId = (caller.getRole() == Role.MEMBER) ? caller.getId() : memberId;
        return ResponseEntity.ok(reservationService.search(
                effectiveMemberId, status, search, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @PostMapping
    public ResponseEntity<ReservationDto> create(@Valid @RequestBody CreateReservationRequest request,
                                                 @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(reservationService.create(request, caller));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ReservationDto> cancel(@PathVariable Long id, @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(reservationService.cancel(id, caller));
    }

    @PostMapping("/{id}/fulfill")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<ReservationDto> fulfill(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.fulfill(id));
    }
}
