package com.library.repository;

import com.library.entity.Feedback;
import com.library.entity.FeedbackStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    @Query("""
        SELECT f FROM Feedback f
        WHERE (:memberId IS NULL OR f.member.id = :memberId)
          AND (:status IS NULL OR f.status = :status)
          AND (:category IS NULL OR LOWER(f.category) = LOWER(:category))
          AND (:search IS NULL OR LOWER(f.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.comments) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.member.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Feedback> searchFeedbacks(@Param("memberId") Long memberId,
                                  @Param("status") FeedbackStatus status,
                                  @Param("category") String category,
                                  @Param("search") String search,
                                  Pageable pageable);

    long countByStatus(FeedbackStatus status);
}
