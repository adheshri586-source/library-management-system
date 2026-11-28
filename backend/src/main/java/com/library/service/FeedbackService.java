package com.library.service;

import com.library.dto.FeedbackDtos.*;
import com.library.entity.Feedback;
import com.library.entity.FeedbackStatus;
import com.library.entity.Role;
import com.library.entity.User;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.FeedbackRepository;
import com.library.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    public FeedbackService(FeedbackRepository feedbackRepository, UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<FeedbackDto> searchFeedbacks(Long memberId, FeedbackStatus status, String category, String search, Pageable pageable) {
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        String normalizedCategory = (category == null || category.isBlank() || "ALL".equalsIgnoreCase(category)) ? null : category.trim();
        return feedbackRepository.searchFeedbacks(memberId, status, normalizedCategory, normalizedSearch, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public FeedbackDto getById(Long id) {
        Feedback f = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found: " + id));
        return toDto(f);
    }

    @Transactional
    public FeedbackDto submitFeedback(CreateFeedbackRequest request, User member) {
        Feedback f = new Feedback();
        f.setMember(member);
        f.setCategory(request.category() != null && !request.category().isBlank() ? request.category().trim().toUpperCase() : "GENERAL");
        f.setTitle(request.title().trim());
        f.setComments(request.comments().trim());
        f.setRating(request.rating() != null ? request.rating() : 5);
        f.setStatus(FeedbackStatus.PENDING);

        return toDto(feedbackRepository.save(f));
    }

    @Transactional
    public FeedbackDto respondFeedback(Long id, RespondFeedbackRequest request, User responder) {
        Feedback f = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found: " + id));

        f.setAdminResponse(request.response().trim());
        f.setRespondedBy(responder);
        f.setStatus(request.status() != null ? request.status() : FeedbackStatus.RESOLVED);

        return toDto(feedbackRepository.save(f));
    }

    @Transactional
    public FeedbackDto updateStatus(Long id, FeedbackStatus status) {
        Feedback f = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback not found: " + id));
        f.setStatus(status);
        return toDto(feedbackRepository.save(f));
    }

    private FeedbackDto toDto(Feedback f) {
        return new FeedbackDto(
                f.getId(),
                f.getMember().getId(),
                f.getMember().getFullName(),
                f.getMember().getEmail(),
                f.getMember().getMembershipCode(),
                f.getCategory(),
                f.getTitle(),
                f.getComments(),
                f.getRating(),
                f.getStatus(),
                f.getAdminResponse(),
                f.getRespondedBy() != null ? f.getRespondedBy().getFullName() : null,
                f.getCreatedAt(),
                f.getUpdatedAt()
        );
    }
}
