package com.library.service;

import com.library.dto.FineDtos.*;
import com.library.entity.*;
import com.library.exception.BusinessRuleException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.FineRepository;
import com.library.repository.LoanRepository;
import com.library.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class FineService {

    private final FineRepository fineRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    public FineService(FineRepository fineRepository,
                       UserRepository userRepository,
                       LoanRepository loanRepository) {
        this.fineRepository = fineRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
    }

    @Transactional(readOnly = true)
    public Page<FineDto> search(Long memberId, FineStatus status, String search, Pageable pageable) {
        String normalized = (search == null || search.isBlank()) ? null : search.trim();
        return fineRepository.searchFines(memberId, status, normalized, pageable).map(this::toDto);
    }

    @Transactional
    public FineDto create(CreateFineRequest request) {
        User member = userRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found: " + request.memberId()));
        Loan loan = null;
        if (request.loanId() != null) {
            loan = loanRepository.findById(request.loanId())
                    .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + request.loanId()));
        }

        Fine fine = new Fine();
        fine.setMember(member);
        fine.setLoan(loan);
        fine.setAmount(request.amount());
        fine.setReason(request.reason().trim());
        fine.setStatus(FineStatus.UNPAID);
        fine.setIssuedDate(LocalDate.now());
        return toDto(fineRepository.save(fine));
    }

    @Transactional
    public FineDto pay(Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found: " + fineId));
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new BusinessRuleException("Only unpaid fines can be marked as paid.");
        }
        fine.setStatus(FineStatus.PAID);
        fine.setPaidDate(LocalDate.now());
        return toDto(fineRepository.save(fine));
    }

    @Transactional
    public FineDto waive(Long fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found: " + fineId));
        if (fine.getStatus() != FineStatus.UNPAID) {
            throw new BusinessRuleException("Only unpaid fines can be waived.");
        }
        fine.setStatus(FineStatus.WAIVED);
        fine.setPaidDate(LocalDate.now());
        return toDto(fineRepository.save(fine));
    }

    private FineDto toDto(Fine f) {
        String bookTitle = (f.getLoan() != null) ? f.getLoan().getBookCopy().getBook().getTitle() : "-";
        return new FineDto(
                f.getId(),
                f.getLoan() != null ? f.getLoan().getId() : null,
                bookTitle,
                f.getMember().getId(),
                f.getMember().getFullName(),
                f.getMember().getEmail(),
                f.getAmount(),
                f.getReason(),
                f.getStatus(),
                f.getIssuedDate(),
                f.getPaidDate()
        );
    }
}
