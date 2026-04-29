package com.library.data.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Seeds the SQLite database with initial sample data on the very first launch.
 *
 * <p>Idempotency is guaranteed via the {@code db_meta} table: once the key
 * {@code "seeded"} is set to {@code "true"} the seeder becomes a no-op.
 */
public final class DatabaseSeeder {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    private DatabaseSeeder() {}

    /**
     * Seeds the database if it has not been seeded yet.
     * Safe to call on every application startup.
     */
    public static void seedIfNeeded() {
        Connection conn = DatabaseManager.getInstance().getConnection();
        if (isAlreadySeeded(conn)) {
            log.info("Database already seeded — skipping.");
            return;
        }
        log.info("First launch detected — seeding database with sample data.");
        try {
            conn.setAutoCommit(false);
            insertAuthors(conn);
            insertBooks(conn);
            insertUsers(conn);
            insertLoans(conn);
            markSeeded(conn);
            conn.commit();
            log.info("Database seeded successfully.");
        } catch (SQLException e) {
            rollbackQuietly(conn);
            throw new RuntimeException("Failed to seed database", e);
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    // -------------------------------------------------------------------------
    // Seed helpers
    // -------------------------------------------------------------------------

    private static void insertAuthors(Connection conn) throws SQLException {
        String sql = "INSERT OR IGNORE INTO authors (id, name, bio, nationality) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Object[][] rows = {
                {"author-1", "George Orwell",
                    "English novelist known for his sharp social commentary and dystopian fiction.",
                    "British"},
                {"author-2", "J.K. Rowling",
                    "British author best known for the Harry Potter fantasy series.",
                    "British"},
                {"author-3", "Frank Herbert",
                    "American author renowned for the science-fiction epic Dune.",
                    "American"},
                {"author-4", "Fyodor Dostoevsky",
                    "Russian novelist celebrated for psychological depth and philosophical themes.",
                    "Russian"},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertBooks(Connection conn) throws SQLException {
        String sql = """
            INSERT OR IGNORE INTO books
                (id, isbn, title, author_id, genre, published_year, total_copies, available_copies)
            VALUES (?,?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Object[][] rows = {
                {"book-1", "978-0451524935", "1984",
                    "author-1", "Dystopian Fiction", 1949, 5, 3},
                {"book-2", "978-0452284241", "Animal Farm",
                    "author-1", "Political Satire", 1945, 4, 4},
                {"book-3", "978-0439708180", "Harry Potter and the Sorcerer's Stone",
                    "author-2", "Fantasy", 1997, 6, 4},
                {"book-4", "978-0441013593", "Dune",
                    "author-3", "Science Fiction", 1965, 3, 2},
                {"book-5", "978-0140449136", "Crime and Punishment",
                    "author-4", "Psychological Fiction", 1866, 3, 2},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setInt(6, (int) r[5]);
                ps.setInt(7, (int) r[6]);
                ps.setInt(8, (int) r[7]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertUsers(Connection conn) throws SQLException {
        String sql = """
            INSERT OR IGNORE INTO users (id, name, email, phone, role, registered_at)
            VALUES (?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Object[][] rows = {
                {"user-1", "Alice Johnson", "alice.johnson@example.com",
                    "555-1001", "LIBRARIAN", "2024-01-15"},
                {"user-2", "Bob Smith", "bob.smith@example.com",
                    "555-1002", "MEMBER", "2024-03-10"},
                {"user-3", "Clara Davis", "clara.davis@example.com",
                    "555-1003", "MEMBER", "2024-06-22"},
                {"user-4", "Daniel Lee", "daniel.lee@example.com",
                    "555-1004", "MEMBER", "2025-01-05"},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setString(6, (String) r[5]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void insertLoans(Connection conn) throws SQLException {
        String sql = """
            INSERT OR IGNORE INTO loans
                (id, user_id, book_id, borrow_date, due_date, return_date, status)
            VALUES (?,?,?,?,?,?,?)""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Object[][] rows = {
                {"loan-1", "user-2", "book-1", "2025-04-01", "2025-04-15", null, "ACTIVE"},
                {"loan-2", "user-3", "book-3", "2025-04-10", "2025-04-24", null, "ACTIVE"},
                {"loan-3", "user-2", "book-4", "2025-03-15", "2025-03-29", "2025-03-28", "RETURNED"},
            };
            for (Object[] r : rows) {
                ps.setString(1, (String) r[0]);
                ps.setString(2, (String) r[1]);
                ps.setString(3, (String) r[2]);
                ps.setString(4, (String) r[3]);
                ps.setString(5, (String) r[4]);
                ps.setString(6, (String) r[5]); // may be null
                ps.setString(7, (String) r[6]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static boolean isAlreadySeeded(Connection conn) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT value FROM db_meta WHERE key = 'seeded'")) {
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && "true".equals(rs.getString("value"));
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private static void markSeeded(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR REPLACE INTO db_meta (key, value) VALUES ('seeded', 'true')")) {
            ps.executeUpdate();
        }
    }

    private static void rollbackQuietly(Connection conn) {
        try { conn.rollback(); } catch (SQLException ignored) {}
    }
}
