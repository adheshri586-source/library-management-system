package com.library.controller;

import com.library.dto.FeedbackDtos.*;
import com.library.entity.FeedbackStatus;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public ResponseEntity<Page<FeedbackDto>> list(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) FeedbackStatus status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User caller) {
        Long effectiveMemberId = (caller.getRole() == Role.MEMBER) ? caller.getId() : memberId;
        return ResponseEntity.ok(feedbackService.searchFeedbacks(
                effectiveMemberId, status, category, search,
                PageRequest.of(page, size, Sort.by("id").descending())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(feedbackService.getById(id));
    }

    @PostMapping
    public ResponseEntity<FeedbackDto> submit(
            @Valid @RequestBody CreateFeedbackRequest request,
            @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(feedbackService.submitFeedback(request, caller));
    }

    @PostMapping("/{id}/respond")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<FeedbackDto> respond(
            @PathVariable Long id,
            @Valid @RequestBody RespondFeedbackRequest request,
            @AuthenticationPrincipal User caller) {
        return ResponseEntity.ok(feedbackService.respondFeedback(id, request, caller));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<FeedbackDto> updateStatus(
            @PathVariable Long id,
            @RequestParam FeedbackStatus status) {
        return ResponseEntity.ok(feedbackService.updateStatus(id, status));
    }
}
