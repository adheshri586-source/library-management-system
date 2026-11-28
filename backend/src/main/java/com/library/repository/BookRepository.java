package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);

    @Query("""
        SELECT DISTINCT b FROM Book b
        LEFT JOIN b.copies c
        WHERE (:categoryId IS NULL OR b.category.id = :categoryId)
          AND (:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(b.author) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:availableOnly = false OR c.status = com.library.entity.CopyStatus.AVAILABLE)
        """)
    Page<Book> searchBooks(@Param("search") String search,
                           @Param("categoryId") Long categoryId,
                           @Param("availableOnly") boolean availableOnly,
                           Pageable pageable);
}
