package com.library.data.repository.impl;

import com.library.data.db.DatabaseManager;
import com.library.data.model.Book;
import com.library.data.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite-backed implementation of {@link BookRepository}.
 * All operations use the shared JDBC connection from {@link DatabaseManager}.
 */
public class BookRepositoryImpl implements BookRepository {

    private static final Logger log = LoggerFactory.getLogger(BookRepositoryImpl.class);

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // -------------------------------------------------------------------------
    // Mapping helper
    // -------------------------------------------------------------------------

    private Book mapRow(ResultSet rs) throws SQLException {
        return Book.builder()
                .id(rs.getString("id"))
                .isbn(rs.getString("isbn"))
                .title(rs.getString("title"))
                .authorId(rs.getString("author_id"))
                .genre(rs.getString("genre"))
                .publishedYear(rs.getInt("published_year"))
                .totalCopies(rs.getInt("total_copies"))
                .availableCopies(rs.getInt("available_copies"))
                .build();
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @Override
    public void save(Book book) {
        String sql = """
            INSERT INTO books (id, isbn, title, author_id, genre,
                               published_year, total_copies, available_copies)
            VALUES (?,?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, book.getId());
            ps.setString(2, book.getIsbn());
            ps.setString(3, book.getTitle());
            ps.setString(4, book.getAuthorId());
            ps.setString(5, book.getGenre());
            ps.setInt(6, book.getPublishedYear());
            ps.setInt(7, book.getTotalCopies());
            ps.setInt(8, book.getAvailableCopies());
            ps.executeUpdate();
            log.debug("Saved book: {}", book.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save book: " + book.getId(), e);
        }
    }

    @Override
    public Optional<Book> findById(String id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find book by id: " + id, e);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = "SELECT * FROM books ORDER BY title";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Book> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all books", e);
        }
    }

    @Override
    public void update(Book book) {
        String sql = """
            UPDATE books SET isbn = ?, title = ?, author_id = ?, genre = ?,
                             published_year = ?, total_copies = ?, available_copies = ?
            WHERE id = ?""";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setString(3, book.getAuthorId());
            ps.setString(4, book.getGenre());
            ps.setInt(5, book.getPublishedYear());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setString(8, book.getId());
            ps.executeUpdate();
            log.debug("Updated book: {}", book.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update book: " + book.getId(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM books WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            log.debug("Deleted book: {}", id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete book: " + id, e);
        }
    }

    // -------------------------------------------------------------------------
    // Domain-specific queries
    // -------------------------------------------------------------------------

    @Override
    public List<Book> findByGenre(String genre) {
        String sql = "SELECT * FROM books WHERE LOWER(genre) = LOWER(?) ORDER BY title";
        return queryList(sql, genre);
    }

    @Override
    public List<Book> findByAuthorId(String authorId) {
        String sql = "SELECT * FROM books WHERE author_id = ? ORDER BY title";
        return queryList(sql, authorId);
    }

    @Override
    public List<Book> findAvailable() {
        String sql = "SELECT * FROM books WHERE available_copies > 0 ORDER BY title";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Book> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch available books", e);
        }
    }

    @Override
    public List<Book> searchByTitle(String titleKeyword) {
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE LOWER(?) ORDER BY title";
        return queryList(sql, "%" + titleKeyword + "%");
    }

    // -------------------------------------------------------------------------
    // Private utility
    // -------------------------------------------------------------------------

    private List<Book> queryList(String sql, String param) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
    }
}
