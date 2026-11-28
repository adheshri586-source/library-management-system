package com.library.service;

import com.library.dto.ReservationDtos.*;
import com.library.entity.*;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.repository.ReservationRepository;
import com.library.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              BookRepository bookRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<ReservationDto> search(Long memberId, ReservationStatus status, String search, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        return reservationRepository.searchReservations(memberId, status, normalized, pageable).map(this::toDto);
    }

    @Transactional
    public ReservationDto create(CreateReservationRequest request, User caller) {
        Long targetMemberId = (caller.getRole() == Role.MEMBER || request.memberId() == null)
                ? caller.getId()
                : request.memberId();

        User member = userRepository.findById(targetMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + targetMemberId));
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + request.bookId()));

        List<ReservationStatus> activeStatuses = List.of(ReservationStatus.PENDING, ReservationStatus.READY);
        if (reservationRepository.existsByBookIdAndMemberIdAndStatusIn(book.getId(), member.getId(), activeStatuses)) {
            throw new BusinessRuleException("Member already has an active reservation for this book.");
        }

        List<Reservation> existingQueue = reservationRepository
                .findByBookIdAndStatusInOrderByQueuePositionAsc(book.getId(), activeStatuses);
        int nextPosition = existingQueue.isEmpty()
                ? 1
                : existingQueue.get(existingQueue.size() - 1).getQueuePosition() + 1;

        Reservation reservation = new Reservation();
        reservation.setBook(book);
        reservation.setMember(member);
        reservation.setRequestDate(Instant.now());
        reservation.setQueuePosition(nextPosition);
        reservation.setStatus(ReservationStatus.PENDING);

        return toDto(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDto cancel(Long reservationId, User caller) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + reservationId));
        if (caller.getRole() == Role.MEMBER && !res.getMember().getId().equals(caller.getId())) {
            throw new BusinessRuleException("Members can only cancel their own reservations.");
        }
        if (res.getStatus() == ReservationStatus.FULFILLED || res.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessRuleException("Reservation is already " + res.getStatus());
        }
        res.setStatus(ReservationStatus.CANCELLED);
        return toDto(reservationRepository.save(res));
    }

    @Transactional
    public ReservationDto fulfill(Long reservationId) {
        Reservation res = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found: " + reservationId));
        if (res.getStatus() != ReservationStatus.PENDING && res.getStatus() != ReservationStatus.READY) {
            throw new BusinessRuleException("Only pending or ready reservations can be fulfilled.");
        }
        res.setStatus(ReservationStatus.FULFILLED);
        return toDto(reservationRepository.save(res));
    }

    private ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getId(),
                r.getBook().getId(),
                r.getBook().getTitle(),
                r.getBook().getIsbn(),
                r.getMember().getId(),
                r.getMember().getFullName(),
                r.getMember().getEmail(),
                r.getRequestDate(),
                r.getQueuePosition(),
                r.getStatus(),
                r.getExpiresAt()
        );
    }
}
