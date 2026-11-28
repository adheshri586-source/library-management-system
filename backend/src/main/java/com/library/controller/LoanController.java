package com.library.controller;

import com.library.dto.LoanDtos.*;
import com.library.entity.LoanStatus;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public ResponseEntity<Page<LoanDto>> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) LoanStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User caller) {
        Long effectiveMemberId = (caller.getRole() == Role.MEMBER) ? caller.getId() : memberId;
        return ResponseEntity.ok(loanService.searchLoans(
                effectiveMemberId, status, search, PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @PostMapping("/issue")
    public ResponseEntity<LoanDto> issue(@Valid @RequestBody IssueLoanRequest request,
                                         @AuthenticationPrincipal User caller) {
        if (caller.getRole() == Role.MEMBER) {
            // Member self-borrowing
            request = new IssueLoanRequest(caller.getId(), request.bookCopyId(), request.bookId(), request.notes());
        }
        return ResponseEntity.ok(loanService.issueLoan(request, caller));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<LoanDto> returnBook(@PathVariable Long id,
                                              @RequestBody(required = false) ReturnLoanRequest request) {
        return ResponseEntity.ok(loanService.returnLoan(id, request));
    }

    @PostMapping("/return-by-barcode")
    public ResponseEntity<LoanDto> returnByBarcode(@RequestParam String barcode,
                                                   @RequestBody(required = false) ReturnLoanRequest request,
                                                   @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(loanService.returnLoanByBarcode(barcode, request, caller));
    }

    @PostMapping("/{id}/renew")
    public ResponseEntity<LoanDto> renew(@PathVariable Long id, @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(loanService.renewLoan(id, caller));
    }
}
