package com.library.controller;

import com.library.dto.FineDtos.*;
import com.library.entity.FineStatus;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.service.FineService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fines")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping
    public ResponseEntity<Page<FineDto>> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) FineStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User caller) {
        Long effectiveMemberId = (caller.getRole() == Role.MEMBER) ? caller.getId() : memberId;
        return ResponseEntity.ok(fineService.search(
                effectiveMemberId, status, search, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<FineDto> create(@Valid @RequestBody CreateFineRequest request) {
        return ResponseEntity.ok(fineService.create(request));
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<FineDto> pay(@PathVariable Long id) {
        return ResponseEntity.ok(fineService.pay(id));
    }

    @PostMapping("/{id}/waive")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<FineDto> waive(@PathVariable Long id) {
        return ResponseEntity.ok(fineService.waive(id));
    }
}
