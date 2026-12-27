package org.example.studentapp.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.studentapp.SceneManager;
import org.example.studentapp.Session;
import org.example.studentapp.db.StudentRepository;
import org.example.studentapp.model.Student;

import java.sql.SQLException;
import java.util.Optional;

public class LoginController {
    @FXML
    private TextField identifierField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label messageLabel;

    private final StudentRepository repository = new StudentRepository();

    @FXML
    protected void onLoginButtonClick() {
        String identifier = identifierField.getText().trim();
        String password = passwordField.getText();

        if (identifier.isEmpty() || password.isEmpty()) {
            showMessage("Please enter your student ID/email and password.", false);
            return;
        }

        try {
            Optional<Student> student = repository.authenticate(identifier, password);
            if (student.isPresent()) {
                Session.login(student.get());
                SceneManager.show("dashboard-view.fxml", "Dashboard");
            } else {
                passwordField.clear();
                showMessage("Invalid student ID/email or password.", false);
            }
        } catch (SQLException e) {
            showMessage("Database error: " + e.getMessage(), false);
        }
    }

    @FXML
    protected void onSignupLinkClick() {
        SceneManager.show("signup-view.fxml", "Sign Up");
    }

    /** Lets other screens (e.g. signup) show a message here and pre-fill the ID. */
    public void prefill(String identifier, String message) {
        identifierField.setText(identifier);
        showMessage(message, true);
        passwordField.requestFocus();
    }

    private void showMessage(String text, boolean success) {
        messageLabel.getStyleClass().setAll("label", success ? "success" : "error");
        messageLabel.setText(text);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }
}
