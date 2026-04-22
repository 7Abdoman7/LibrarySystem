package com.library.data.repository.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.library.data.model.Loan;
import com.library.data.model.Loan.LoanStatus;
import com.library.data.repository.LoanRepository;
import com.library.data.util.DataPathResolver;
import com.library.data.util.JsonFileHandler;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class LoanRepositoryImpl implements LoanRepository {

    private static final String FILE_PATH = DataPathResolver.resolve("loans.json");
    private final JsonFileHandler<Loan> handler;

    public LoanRepositoryImpl() {
        this.handler = new JsonFileHandler<>(FILE_PATH, new TypeReference<>() {});
    }

    @Override
    public void save(Loan loan) {
        List<Loan> loans = handler.readAll();
        loans.add(loan);
        handler.writeAll(loans);
    }

    @Override
    public Optional<Loan> findById(String id) {
        return handler.readAll().stream()
                .filter(l -> l.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Loan> findAll() {
        return handler.readAll();
    }

    @Override
    public void update(Loan updated) {
        List<Loan> loans = handler.readAll().stream()
                .map(l -> l.getId().equals(updated.getId()) ? updated : l)
                .collect(Collectors.toList());
        handler.writeAll(loans);
    }

    @Override
    public void deleteById(String id) {
        List<Loan> loans = handler.readAll().stream()
                .filter(l -> !l.getId().equals(id))
                .collect(Collectors.toList());
        handler.writeAll(loans);
    }

    @Override
    public List<Loan> findByUserId(String userId) {
        return handler.readAll().stream()
                .filter(l -> l.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByBookId(String bookId) {
        return handler.readAll().stream()
                .filter(l -> l.getBookId().equals(bookId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return handler.readAll().stream()
                .filter(l -> l.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public long countActiveByUserId(String userId) {
        return handler.readAll().stream()
                .filter(l -> l.getUserId().equals(userId) && l.getStatus() == LoanStatus.ACTIVE)
                .count();
    }
}
