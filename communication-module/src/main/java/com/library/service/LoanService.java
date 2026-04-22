package com.library.service;

import com.library.data.model.Book;
import com.library.data.model.Loan;
import com.library.data.model.Loan.LoanStatus;
import com.library.data.repository.BookRepository;
import com.library.data.repository.LoanRepository;
import com.library.data.repository.UserRepository;
import com.library.dto.LoanDTO;
import com.library.exception.BookNotFoundException;
import com.library.exception.BookUnavailableException;
import com.library.exception.BorrowLimitExceededException;
import com.library.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for loan (borrow/return) operations.
 *
 * Business rules enforced:
 * - Max 5 active loans per user
 * - Book must have available copies
 * - Due date = borrow date + 14 days
 */
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);
    private static final int MAX_BORROW_LIMIT    = 5;
    private static final int LOAN_DURATION_DAYS  = 14;

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public LoanService(LoanRepository loanRepository,
                       BookRepository bookRepository,
                       UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public LoanDTO borrowBook(String userId, String bookId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        long activeLoans = loanRepository.countActiveByUserId(userId);
        if (activeLoans >= MAX_BORROW_LIMIT) {
            throw new BorrowLimitExceededException(userId, MAX_BORROW_LIMIT);
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        if (book.getAvailableCopies() <= 0) {
            throw new BookUnavailableException(bookId);
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.update(book);

        LocalDate today = LocalDate.now();
        Loan loan = Loan.builder()
                .id(UUID.randomUUID().toString())
                .userId(userId)
                .bookId(bookId)
                .borrowDate(today)
                .dueDate(today.plusDays(LOAN_DURATION_DAYS))
                .status(LoanStatus.ACTIVE)
                .build();
        loanRepository.save(loan);
        log.info("User {} borrowed book {} (loan={})", userId, bookId, loan.getId());

        return toDTO(loan);
    }

    public LoanDTO returnBook(String loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));

        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);
        loanRepository.update(loan);

        Book book = bookRepository.findById(loan.getBookId())
                .orElseThrow(() -> new BookNotFoundException(loan.getBookId()));
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.update(book);

        log.info("Loan {} returned", loanId);
        return toDTO(loan);
    }

    /** All loans in the system (for LoansController "All" filter). */
    public List<LoanDTO> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<LoanDTO> getActiveLoans() {
        return loanRepository.findAll().stream()
                .map(this::toDTO)
                .filter(loan -> loan.getStatus() == LoanStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    public List<LoanDTO> getLoansByUser(String userId) {
        return loanRepository.findByUserId(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private LoanDTO toDTO(Loan loan) {
        String userName = userRepository.findById(loan.getUserId())
                .map(u -> u.getName())
                .orElse("Unknown User");

        String bookTitle = bookRepository.findById(loan.getBookId())
                .map(b -> b.getTitle())
                .orElse("Unknown Book");

        return LoanDTO.builder()
                .id(loan.getId())
                .userId(loan.getUserId())
                .userName(userName)
                .bookId(loan.getBookId())
                .bookTitle(bookTitle)
                .borrowDate(loan.getBorrowDate())
                .dueDate(loan.getDueDate())
                .returnDate(loan.getReturnDate())
                .status(resolveStatus(loan))
                .build();
    }

    private LoanStatus resolveStatus(Loan loan) {
        if (loan.getStatus() == LoanStatus.RETURNED || loan.getReturnDate() != null) {
            return LoanStatus.RETURNED;
        }
        if (loan.getDueDate() != null && loan.getDueDate().isBefore(LocalDate.now())) {
            return LoanStatus.OVERDUE;
        }
        return LoanStatus.ACTIVE;
    }
}
