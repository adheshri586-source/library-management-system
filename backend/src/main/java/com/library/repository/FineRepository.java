package com.library.repository;

import com.library.entity.Fine;
import com.library.entity.FineStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface FineRepository extends JpaRepository<Fine, Long> {
    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") FineStatus status);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.member.id = :memberId AND f.status = :status")
    BigDecimal sumAmountByMemberAndStatus(@Param("memberId") Long memberId, @Param("status") FineStatus status);

    @Query("""
        SELECT f FROM Fine f
        WHERE (:memberId IS NULL OR f.member.id = :memberId)
          AND (:status IS NULL OR f.status = :status)
          AND (:search IS NULL OR LOWER(f.member.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(f.reason) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Fine> searchFines(@Param("memberId") Long memberId,
                           @Param("status") FineStatus status,
                           @Param("search") String search,
                           Pageable pageable);
}
