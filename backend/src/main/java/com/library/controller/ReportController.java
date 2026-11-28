package com.library.controller;

import com.library.dto.LoanDtos.LoanDto;
import com.library.dto.ReportDtos.DashboardSummaryDto;
import com.library.service.LoanService;
import com.library.service.ReportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final LoanService loanService;

    public ReportController(ReportService reportService, LoanService loanService) {
        this.reportService = reportService;
        this.loanService = loanService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryDto> dashboard() {
        return ResponseEntity.ok(reportService.getDashboardSummary());
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<Page<LoanDto>> overdue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(reportService.getOverdueReport(PageRequest.of(page, size, Sort.by("dueDate").ascending())));
    }

    @GetMapping("/activity")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<Page<LoanDto>> activity(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(loanService.searchLoans(null, null, null, PageRequest.of(page, size, Sort.by("id").descending())));
    }
}
