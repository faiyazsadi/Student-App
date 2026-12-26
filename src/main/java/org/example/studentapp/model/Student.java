package org.example.studentapp.model;

import java.time.LocalDateTime;

/** A registered student. The password hash is never exposed through this class. */
public record Student(
        int id,
        String studentId,
        String name,
        String email,
        String department,
        LocalDateTime createdAt
) {
}
