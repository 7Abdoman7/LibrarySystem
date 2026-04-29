package com.library.data.repository.impl;

import com.library.data.db.DatabaseManager;
import com.library.data.model.User;
import com.library.data.model.User.UserRole;
import com.library.data.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite-backed implementation of {@link UserRepository}.
 */
public class UserRepositoryImpl implements UserRepository {

    private static final Logger log = LoggerFactory.getLogger(UserRepositoryImpl.class);

    private Connection conn() {
        return DatabaseManager.getInstance().getConnection();
    }

    // -------------------------------------------------------------------------
    // Mapping helper
    // -------------------------------------------------------------------------

    private User mapRow(ResultSet rs) throws SQLException {
        String registeredAtStr = rs.getString("registered_at");
        LocalDate registeredAt = (registeredAtStr != null)
                ? LocalDate.parse(registeredAtStr) : null;

        return User.builder()
                .id(rs.getString("id"))
                .name(rs.getString("name"))
                .email(rs.getString("email"))
                .phone(rs.getString("phone"))
                .role(UserRole.valueOf(rs.getString("role")))
                .registeredAt(registeredAt)
                .build();
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @Override
    public void save(User user) {
        String sql = """
            INSERT INTO users (id, name, email, phone, role, registered_at)
            VALUES (?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole().name());
            ps.setString(6, user.getRegisteredAt() != null
                    ? user.getRegisteredAt().toString() : null);
            ps.executeUpdate();
            log.debug("Saved user: {}", user.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user: " + user.getId(), e);
        }
    }

    @Override
    public Optional<User> findById(String id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by id: " + id, e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY name";
        try (PreparedStatement ps = conn().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<User> list = new ArrayList<>();
            while (rs.next()) list.add(mapRow(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all users", e);
        }
    }

    @Override
    public void update(User user) {
        String sql = """
            UPDATE users SET name = ?, email = ?, phone = ?, role = ?, registered_at = ?
            WHERE id = ?""";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getRegisteredAt() != null
                    ? user.getRegisteredAt().toString() : null);
            ps.setString(6, user.getId());
            ps.executeUpdate();
            log.debug("Updated user: {}", user.getId());
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user: " + user.getId(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        try (PreparedStatement ps = conn().prepareStatement(
                "DELETE FROM users WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
            log.debug("Deleted user: {}", id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user: " + id, e);
        }
    }

    // -------------------------------------------------------------------------
    // Domain-specific queries
    // -------------------------------------------------------------------------

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email: " + email, e);
        }
    }
}
