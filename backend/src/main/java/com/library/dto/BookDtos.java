package com.library.dto;

import com.library.entity.CopyStatus;
import jakarta.validation.constraints.*;
import java.util.List;

public final class BookDtos {
    private BookDtos() {}

    public record CategoryDto(Long id, String name, String description) {}

    public record CategoryRequest(
            @NotBlank(message = "Category name is required") @Size(max = 100) String name,
            @Size(max = 255) String description
    ) {}

    public record BookCopyDto(
            Long id,
            Long bookId,
            String barcode,
            CopyStatus status,
            String conditionNotes
    ) {}

    public record BookCopyRequest(
            @NotBlank(message = "Barcode is required") @Size(max = 60) String barcode,
            CopyStatus status,
            @Size(max = 255) String conditionNotes
    ) {}

    public record BookRequest(
            @NotBlank(message = "ISBN is required") @Size(max = 20) String isbn,
            @NotBlank(message = "Title is required") @Size(max = 200) String title,
            @NotBlank(message = "Author is required") @Size(max = 150) String author,
            @Size(max = 150) String publisher,
            @Min(1000) @Max(2100) Integer publicationYear,
            @NotNull(message = "Category is required") Long categoryId,
            @Size(max = 60) String shelfLocation,
            @Size(max = 4000) String description,
            @Min(0) @Max(100) Integer initialCopies
    ) {}

    public record BookDto(
            Long id,
            String isbn,
            String title,
            String author,
            String publisher,
            Integer publicationYear,
            Long categoryId,
            String categoryName,
            String shelfLocation,
            String description,
            long totalCopies,
            long availableCopies,
            List<BookCopyDto> copies
    ) {}
}
