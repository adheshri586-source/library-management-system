package com.library.dto;

import com.library.entity.FeedbackStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class FeedbackDtos {
    private FeedbackDtos() {}

    public record CreateFeedbackRequest(
            @Size(max = 50) String category,
            @NotBlank(message = "Title is required") @Size(max = 150) String title,
            @NotBlank(message = "Comments are required") @Size(max = 2000) String comments,
            @Min(1) @Max(5) Integer rating
    ) {}

    public record RespondFeedbackRequest(
            @NotBlank(message = "Response message is required") @Size(max = 2000) String response,
            FeedbackStatus status
    ) {}

    public record FeedbackDto(
            Long id,
            Long memberId,
            String memberName,
            String memberEmail,
            String memberCode,
            String category,
            String title,
            String comments,
            int rating,
            FeedbackStatus status,
            String adminResponse,
            String respondedByName,
            Instant createdAt,
            Instant updatedAt
    ) {}
}
