package com.library.repository;

import com.library.entity.BookCopy;
import com.library.entity.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    List<BookCopy> findByBookId(Long bookId);
    Optional<BookCopy> findByBarcode(String barcode);
    boolean existsByBarcode(String barcode);
    long countByBookIdAndStatus(Long bookId, CopyStatus status);
    long countByStatus(CopyStatus status);
    Optional<BookCopy> findFirstByBookIdAndStatus(Long bookId, CopyStatus status);
}
