package org.example.studentapp;

import org.example.studentapp.model.Student;

/** Holds the currently logged-in student for the lifetime of the app. */
public final class Session {
    private static Student currentStudent;

    private Session() {
    }

    public static Student getCurrentStudent() {
        return currentStudent;
    }

    public static void login(Student student) {
        currentStudent = student;
    }

    public static void logout() {
        currentStudent = null;
    }
}
