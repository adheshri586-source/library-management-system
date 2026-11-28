package com.library.repository;

import com.library.entity.Reservation;
import com.library.entity.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByBookIdAndStatusInOrderByQueuePositionAsc(Long bookId, List<ReservationStatus> statuses);
    Optional<Reservation> findFirstByBookIdAndStatusOrderByQueuePositionAsc(Long bookId, ReservationStatus status);
    boolean existsByBookIdAndMemberIdAndStatusIn(Long bookId, Long memberId, List<ReservationStatus> statuses);
    long countByStatusIn(List<ReservationStatus> statuses);

    @Query("""
        SELECT r FROM Reservation r
        WHERE (:memberId IS NULL OR r.member.id = :memberId)
          AND (:status IS NULL OR r.status = :status)
          AND (:search IS NULL OR LOWER(r.book.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(r.member.fullName) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Reservation> searchReservations(@Param("memberId") Long memberId,
                                         @Param("status") ReservationStatus status,
                                         @Param("search") String search,
                                         Pageable pageable);
}
