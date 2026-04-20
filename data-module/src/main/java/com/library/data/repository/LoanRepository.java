package com.library.data.repository;

import com.library.data.model.Loan;
import com.library.data.model.Loan.LoanStatus;
import java.util.List;

public interface LoanRepository extends Repository<Loan, String> {
    List<Loan> findByUserId(String userId);
    List<Loan> findByBookId(String bookId);
    List<Loan> findByStatus(LoanStatus status);
    long countActiveByUserId(String userId);
}
