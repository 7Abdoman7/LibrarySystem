package com.library.data.repository.impl;

import com.library.data.db.DatabaseManager;
import com.library.data.model.Author;
import com.library.data.repository.AuthorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite-backed implementation of {@link AuthorRepository}.
 */
public class AuthorRepositoryImpl implements AuthorRepository {

    private static final Logger log = LoggerFactory.getLogger(AuthorRepositoryImpl.class);

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // -------------------------------------------------------------------------
    // Mapping helper
    // -------------------------------------------------------------------------

    private Author mapRow(ResultSet rs) throws SQLException {
        return Author.builder()
                .id(rs.getString("id"))
                .name(rs.getString("name"))
                .bio(rs.getString("bio"))
                .nationality(rs.getString("nationality"))
                .build();
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @Override
    public void save(Author author) {
        String sql = "INSERT INTO authors (id, name, bio, nationality) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, author.getId());
            ps.setString(2, author.getName());
            ps.setString(3, author.getBio());
            ps.setString(4, author.getNationality());
            ps.executeUpdate();
            log.debug("Saved author: {}", author.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save author: " + author.getId(), e);
        }
    }

    @Override
    public Optional<Author> findById(String id) {
        String sql = "SELECT * FROM authors WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find author by id: " + id, e);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = "SELECT * FROM authors ORDER BY name";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Author> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all authors", e);
        }
    }

    @Override
    public void update(Author author) {
        String sql = "UPDATE authors SET name = ?, bio = ?, nationality = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, author.getName());
            ps.setString(2, author.getBio());
            ps.setString(3, author.getNationality());
            ps.setString(4, author.getId());
            ps.executeUpdate();
            log.debug("Updated author: {}", author.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update author: " + author.getId(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM authors WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            log.debug("Deleted author: {}", id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete author: " + id, e);
        }
    }

    // -------------------------------------------------------------------------
    // Domain-specific queries
    // -------------------------------------------------------------------------

    @Override
    public List<Author> searchByName(String nameKeyword) {
        String sql = "SELECT * FROM authors WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + nameKeyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                List<Author> list = new ArrayList<>();
                while (rs.next()) list.add(mapRow(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Author name search failed", e);
        }
    }
}
