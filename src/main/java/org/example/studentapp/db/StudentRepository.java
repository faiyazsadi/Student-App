package org.example.studentapp.db;

import org.example.studentapp.model.Student;
import org.example.studentapp.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** All SQL for the students table. Uses PreparedStatement everywhere to prevent SQL injection. */
public class StudentRepository {
    private static final DateTimeFormatter SQLITE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String COLUMNS = "id, student_id, name, email, department, created_at";

    public boolean existsByStudentId(String studentId) throws SQLException {
        return exists("SELECT 1 FROM students WHERE student_id = ?", studentId);
    }

    public boolean existsByEmail(String email) throws SQLException {
        return exists("SELECT 1 FROM students WHERE email = ?", email);
    }

    public void register(String studentId, String name, String email, String department, String password)
            throws SQLException {
        String sql = "INSERT INTO students (student_id, name, email, department, password_hash) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.setString(4, department);
            ps.setString(5, PasswordHasher.hash(password));
            ps.executeUpdate();
        }
    }

    /** Looks a student up by student ID or email and checks the password. */
    public Optional<Student> authenticate(String idOrEmail, String password) throws SQLException {
        String sql = "SELECT " + COLUMNS + ", password_hash FROM students WHERE student_id = ? OR email = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idOrEmail);
            ps.setString(2, idOrEmail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordHasher.verify(password, rs.getString("password_hash"))) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM students ORDER BY student_id";
        List<Student> students = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(map(rs));
            }
        }
        return students;
    }

    private boolean exists(String sql, String value) throws SQLException {
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("department"),
                LocalDateTime.parse(rs.getString("created_at"), SQLITE_TIME)
        );
    }
}
