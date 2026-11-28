package com.library.service;

import com.library.dto.BookDtos.*;
import com.library.entity.Book;
import com.library.entity.BookCopy;
import com.library.entity.Category;
import com.library.entity.CopyStatus;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookCopyRepository;
import com.library.repository.BookRepository;
import com.library.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final BookCopyRepository bookCopyRepository;
    private final CategoryRepository categoryRepository;

    public BookService(BookRepository bookRepository,
                       BookCopyRepository bookCopyRepository,
                       CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.bookCopyRepository = bookCopyRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public Page<BookDto> search(String search, Long categoryId, boolean availableOnly, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        return bookRepository.searchBooks(normalized, categoryId, availableOnly, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public BookDto getById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        return toDto(book);
    }

    @Transactional
    public BookDto create(BookRequest request) {
        String isbn = request.isbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new BusinessRuleException("A book with ISBN " + isbn + " already exists.");
        }
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setPublisher(request.publisher());
        book.setPublicationYear(request.publicationYear());
        book.setCategory(category);
        book.setShelfLocation(request.shelfLocation());
        book.setDescription(request.description());

        Book saved = bookRepository.save(book);
        int copies = request.initialCopies() != null ? request.initialCopies() : 1;
        for (int i = 1; i <= copies; i++) {
            BookCopy copy = new BookCopy();
            copy.setBook(saved);
            copy.setBarcode("BC-" + saved.getId() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
            copy.setStatus(CopyStatus.AVAILABLE);
            copy.setConditionNotes("New acquisition");
            bookCopyRepository.save(copy);
        }

        return toDto(bookRepository.findById(saved.getId()).orElse(saved));
    }

    @Transactional
    public BookDto update(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        String isbn = request.isbn().trim();
        if (!book.getIsbn().equals(isbn) && bookRepository.existsByIsbn(isbn)) {
            throw new BusinessRuleException("Another book already uses ISBN " + isbn);
        }

        book.setIsbn(isbn);
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setPublisher(request.publisher());
        book.setPublicationYear(request.publicationYear());
        book.setCategory(category);
        book.setShelfLocation(request.shelfLocation());
        book.setDescription(request.description());

        return toDto(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        boolean hasIssued = bookCopyRepository.countByBookIdAndStatus(id, CopyStatus.ISSUED) > 0;
        if (hasIssued) {
            throw new BusinessRuleException("Cannot delete book while copies are currently issued.");
        }
        bookRepository.delete(book);
    }

    @Transactional
    public BookCopyDto addCopy(Long bookId, BookCopyRequest request) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        String barcode = request.barcode().trim();
        if (bookCopyRepository.existsByBarcode(barcode)) {
            throw new BusinessRuleException("Barcode already exists: " + barcode);
        }
        BookCopy copy = new BookCopy();
        copy.setBook(book);
        copy.setBarcode(barcode);
        copy.setStatus(request.status() != null ? request.status() : CopyStatus.AVAILABLE);
        copy.setConditionNotes(request.conditionNotes());
        BookCopy saved = bookCopyRepository.save(copy);
        return toCopyDto(saved);
    }

    @Transactional
    public BookCopyDto updateCopyStatus(Long copyId, CopyStatus status, String conditionNotes) {
        BookCopy copy = bookCopyRepository.findById(copyId)
                .orElseThrow(() -> new ResourceNotFoundException("Book copy not found: " + copyId));
        if (copy.getStatus() == CopyStatus.ISSUED && status != CopyStatus.ISSUED) {
            throw new BusinessRuleException("Return the active loan before changing copy status.");
        }
        copy.setStatus(status);
        if (conditionNotes != null) {
            copy.setConditionNotes(conditionNotes);
        }
        return toCopyDto(bookCopyRepository.save(copy));
    }

    private BookDto toDto(Book book) {
        List<BookCopy> copyEntities = bookCopyRepository.findByBookId(book.getId());
        List<BookCopyDto> copyDtos = copyEntities.stream().map(this::toCopyDto).toList();
        long available = copyEntities.stream().filter(c -> c.getStatus() == CopyStatus.AVAILABLE).count();
        return new BookDto(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getPublicationYear(),
                book.getCategory().getId(),
                book.getCategory().getName(),
                book.getShelfLocation(),
                book.getDescription(),
                copyEntities.size(),
                available,
                copyDtos
        );
    }

    private BookCopyDto toCopyDto(BookCopy c) {
        return new BookCopyDto(c.getId(), c.getBook().getId(), c.getBarcode(), c.getStatus(), c.getConditionNotes());
    }
}
