package com.library.data.repository.impl;

import com.library.data.db.DatabaseManager;
import com.library.data.model.Loan;
import com.library.data.model.Loan.LoanStatus;
import com.library.data.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite-backed implementation of {@link LoanRepository}.
 *
 * <p>Date columns are stored as ISO-8601 TEXT strings (SQLite has no native DATE type).
 */
public class LoanRepositoryImpl implements LoanRepository {

    private static final Logger log = LoggerFactory.getLogger(LoanRepositoryImpl.class);

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // -------------------------------------------------------------------------
    // Mapping helper
    // -------------------------------------------------------------------------

    private Loan mapRow(ResultSet rs) throws SQLException {
        String borrowDateStr  = rs.getString("borrow_date");
        String dueDateStr     = rs.getString("due_date");
        String returnDateStr  = rs.getString("return_date");

        return Loan.builder()
                .id(rs.getString("id"))
                .userId(rs.getString("user_id"))
                .bookId(rs.getString("book_id"))
                .borrowDate(borrowDateStr  != null ? LocalDate.parse(borrowDateStr)  : null)
                .dueDate(dueDateStr        != null ? LocalDate.parse(dueDateStr)     : null)
                .returnDate(returnDateStr  != null ? LocalDate.parse(returnDateStr)  : null)
                .status(LoanStatus.valueOf(rs.getString("status")))
                .build();
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @Override
    public void save(Loan loan) {
        String sql = """
            INSERT INTO loans (id, user_id, book_id, borrow_date, due_date, return_date, status)
            VALUES (?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, loan.getId());
            ps.setString(2, loan.getUserId());
            ps.setString(3, loan.getBookId());
            ps.setString(4, dateStr(loan.getBorrowDate()));
            ps.setString(5, dateStr(loan.getDueDate()));
            ps.setString(6, dateStr(loan.getReturnDate()));
            ps.setString(7, loan.getStatus().name());
            ps.executeUpdate();
            log.debug("Saved loan: {}", loan.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save loan: " + loan.getId(), e);
        }
    }

    @Override
    public Optional<Loan> findById(String id) {
        String sql = "SELECT * FROM loans WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find loan by id: " + id, e);
        }
    }

    @Override
    public List<Loan> findAll() {
        String sql = "SELECT * FROM loans ORDER BY borrow_date DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Loan> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all loans", e);
        }
    }

    @Override
    public void update(Loan loan) {
        String sql = """
            UPDATE loans
            SET user_id = ?, book_id = ?, borrow_date = ?, due_date = ?,
                return_date = ?, status = ?
            WHERE id = ?""";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, loan.getUserId());
            ps.setString(2, loan.getBookId());
            ps.setString(3, dateStr(loan.getBorrowDate()));
            ps.setString(4, dateStr(loan.getDueDate()));
            ps.setString(5, dateStr(loan.getReturnDate()));
            ps.setString(6, loan.getStatus().name());
            ps.setString(7, loan.getId());
            ps.executeUpdate();
            log.debug("Updated loan: {}", loan.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update loan: " + loan.getId(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM loans WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            log.debug("Deleted loan: {}", id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete loan: " + id, e);
        }
    }

    // -------------------------------------------------------------------------
    // Domain-specific queries
    // -------------------------------------------------------------------------

    @Override
    public List<Loan> findByUserId(String userId) {
        return queryByParam(
                "SELECT * FROM loans WHERE user_id = ? ORDER BY borrow_date DESC", userId);
    }

    @Override
    public List<Loan> findByBookId(String bookId) {
        return queryByParam(
                "SELECT * FROM loans WHERE book_id = ? ORDER BY borrow_date DESC", bookId);
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return queryByParam(
                "SELECT * FROM loans WHERE status = ? ORDER BY borrow_date DESC",
                status.name());
    }

    @Override
    public long countActiveByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE user_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to count active loans for user: " + userId, e);
        }
    }

    // -------------------------------------------------------------------------
    // Private utilities
    // -------------------------------------------------------------------------

    private List<Loan> queryByParam(String sql, String param) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                List<Loan> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Loan query failed: " + sql, e);
        }
    }

    private static String dateStr(LocalDate date) {
        return date != null ? date.toString() : null;
    }
}
