package org.example.studentapp.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the SQLite database file and creates the schema on first run.
 * The file is students.db in the project folder (the working directory when you run
 * the app from IntelliJ or with mvnw javafx:run).
 */
public final class Database {
    // Override with -Dstudentapp.db=/some/other/file.db if needed.
    private static final Path DB_PATH = Path.of(System.getProperty("studentapp.db",
            Path.of(System.getProperty("user.dir"), "students.db").toString()));
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static Path getPath() {
        return DB_PATH;
    }

    /** Creates the database file and tables if they don't exist yet. Call once at startup. */
    public static void initialize() {
        try {
            Files.createDirectories(DB_PATH.getParent());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create database folder " + DB_PATH.getParent(), e);
        }
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id            INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id    TEXT NOT NULL UNIQUE,
                    name          TEXT NOT NULL,
                    email         TEXT NOT NULL UNIQUE COLLATE NOCASE,
                    department    TEXT NOT NULL,
                    password_hash TEXT NOT NULL,
                    created_at    TEXT NOT NULL DEFAULT (datetime('now', 'localtime'))
                )
                """;
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot initialize database at " + DB_PATH, e);
        }
    }
}
