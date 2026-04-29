package com.library.data.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton database manager for the Library System SQLite database.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Locate (or create) the {@code library.db} file next to the project {@code /data} dir</li>
 *   <li>Open and hold a single shared JDBC connection</li>
 *   <li>Create all tables (DDL) on first run</li>
 *   <li>Enable SQLite foreign-key enforcement</li>
 * </ul>
 *
 * <p>The DB file location is resolved in this order:
 * <ol>
 *   <li>System property {@code library.db.path} (absolute path to the .db file)</li>
 *   <li>Project root {@code /data/library.db} (detected by walking up for pom.xml)</li>
 *   <li>Fallback: {@code ~/.library-system/data/library.db}</li>
 * </ol>
 */
public final class DatabaseManager {

    private static final Logger log = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String DB_PATH_PROPERTY = "library.db.path";
    private static final String FALLBACK_DIR     = ".library-system/data";

    private static DatabaseManager instance;
    private Connection connection;

    // -------------------------------------------------------------------------
    // Singleton
    // -------------------------------------------------------------------------

    private DatabaseManager() {
        String dbPath = resolveDbPath();
        log.info("Using SQLite database at: {}", dbPath);
        try {
            // Ensure parent directory exists
            Path dbFile = Paths.get(dbPath);
            Files.createDirectories(dbFile.getParent());

            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            applyPragmas();
            createSchema();
            log.info("Database initialised successfully.");
        } catch (SQLException | IOException e) {
            throw new RuntimeException("Failed to initialise SQLite database at: " + dbPath, e);
        }
    }

    /** Returns the application-wide singleton instance. */
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /** Returns the shared JDBC connection. */
    public Connection getConnection() {
        return connection;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private void applyPragmas() throws SQLException {
        try (Statement st = connection.createStatement()) {
            // Enable foreign-key constraints (off by default in SQLite)
            st.execute("PRAGMA foreign_keys = ON");
            // Write-ahead logging for better concurrency
            st.execute("PRAGMA journal_mode = WAL");
        }
    }

    private void createSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {

            // --- Authors ---
            st.execute("""
                CREATE TABLE IF NOT EXISTS authors (
                    id          TEXT PRIMARY KEY,
                    name        TEXT NOT NULL,
                    bio         TEXT,
                    nationality TEXT
                )""");

            // --- Books ---
            st.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    id               TEXT PRIMARY KEY,
                    isbn             TEXT UNIQUE,
                    title            TEXT NOT NULL,
                    author_id        TEXT REFERENCES authors(id) ON DELETE SET NULL,
                    genre            TEXT,
                    published_year   INTEGER,
                    total_copies     INTEGER NOT NULL DEFAULT 0,
                    available_copies INTEGER NOT NULL DEFAULT 0
                )""");

            // --- Users ---
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id            TEXT PRIMARY KEY,
                    name          TEXT NOT NULL,
                    email         TEXT UNIQUE NOT NULL,
                    phone         TEXT,
                    role          TEXT NOT NULL DEFAULT 'MEMBER',
                    registered_at TEXT
                )""");

            // --- Loans ---
            st.execute("""
                CREATE TABLE IF NOT EXISTS loans (
                    id          TEXT PRIMARY KEY,
                    user_id     TEXT REFERENCES users(id) ON DELETE CASCADE,
                    book_id     TEXT REFERENCES books(id) ON DELETE CASCADE,
                    borrow_date TEXT,
                    due_date    TEXT,
                    return_date TEXT,
                    status      TEXT NOT NULL DEFAULT 'ACTIVE'
                )""");

            // --- Metadata (used by DatabaseSeeder) ---
            st.execute("""
                CREATE TABLE IF NOT EXISTS db_meta (
                    key   TEXT PRIMARY KEY,
                    value TEXT
                )""");

            log.debug("Schema verified / created.");
        }
    }

    private static String resolveDbPath() {
        // 1. Explicit system property
        String prop = System.getProperty(DB_PATH_PROPERTY);
        if (prop != null && !prop.isBlank()) {
            return Paths.get(prop).toAbsolutePath().normalize().toString();
        }

        // 2. Walk up to project root (contains pom.xml + 3 module dirs)
        Path projectRoot = findProjectRoot(Paths.get("").toAbsolutePath().normalize());
        if (projectRoot == null) {
            projectRoot = findProjectRoot(resolveCodeSourceLocation());
        }
        if (projectRoot != null) {
            return projectRoot.resolve("data").resolve("library.db")
                              .toAbsolutePath().normalize().toString();
        }

        // 3. Fallback to home directory
        return Paths.get(System.getProperty("user.home"), FALLBACK_DIR, "library.db")
                    .toAbsolutePath().normalize().toString();
    }

    private static Path findProjectRoot(Path start) {
        if (start == null) return null;
        Path current = start;
        while (current != null) {
            if (Files.exists(current.resolve("pom.xml"))
                    && Files.isDirectory(current.resolve("data-module"))
                    && Files.isDirectory(current.resolve("communication-module"))
                    && Files.isDirectory(current.resolve("frontend-module"))) {
                return current;
            }
            current = current.getParent();
        }
        return null;
    }

    private static Path resolveCodeSourceLocation() {
        try {
            Path location = Paths.get(DatabaseManager.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            return Files.isRegularFile(location) ? location.getParent() : location;
        } catch (URISyntaxException | NullPointerException ex) {
            return null;
        }
    }
}
