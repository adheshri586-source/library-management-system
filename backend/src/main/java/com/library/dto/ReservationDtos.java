package com.library.dto;

import com.library.entity.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

public final class ReservationDtos {
    private ReservationDtos() {}

    public record CreateReservationRequest(
            @NotNull(message = "Book ID is required") Long bookId,
            Long memberId
    ) {}

    public record ReservationDto(
            Long id,
            Long bookId,
            String bookTitle,
            String bookIsbn,
            Long memberId,
            String memberName,
            String memberEmail,
            Instant requestDate,
            int queuePosition,
            ReservationStatus status,
            LocalDate expiresAt
    ) {}
}
