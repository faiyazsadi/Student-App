package org.example.studentapp.controller;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.studentapp.SceneManager;
import org.example.studentapp.db.StudentRepository;

import java.sql.SQLException;

public class SignupController {
    @FXML
    private TextField nameField;
    @FXML
    private TextField studentIdField;
    @FXML
    private TextField emailField;
    @FXML
    private ComboBox<String> departmentBox;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Label messageLabel;

    private final StudentRepository repository = new StudentRepository();

    // Called automatically by FXMLLoader after the @FXML fields are injected.
    @FXML
    public void initialize() {
        departmentBox.getItems().addAll("CSE", "EEE", "ME", "CE", "ECE", "BME", "IEM", "URP", "Architecture");
    }

    @FXML
    protected void onSignupButtonClick() {
        String name = nameField.getText().trim();
        String studentId = studentIdField.getText().trim();
        String email = emailField.getText().trim();
        String department = departmentBox.getValue();
        String password = passwordField.getText();
        String confirm = confirmPasswordField.getText();

        String error = validate(name, studentId, email, department, password, confirm);
        if (error != null) {
            showError(error);
            return;
        }

        try {
            if (repository.existsByStudentId(studentId)) {
                showError("A student with ID " + studentId + " is already registered.");
                return;
            }
            if (repository.existsByEmail(email)) {
                showError("This email is already registered.");
                return;
            }
            repository.register(studentId, name, email, department, password);
        } catch (SQLException e) {
            showError("Database error: " + e.getMessage());
            return;
        }

        LoginController login = SceneManager.show("login-view.fxml", "Login");
        login.prefill(studentId, "Account created! Please log in.");
    }

    @FXML
    protected void onLoginLinkClick() {
        SceneManager.show("login-view.fxml", "Login");
    }

    private String validate(String name, String studentId, String email, String department,
                            String password, String confirm) {
        if (name.isEmpty() || studentId.isEmpty() || email.isEmpty() || department == null || password.isEmpty()) {
            return "Please fill in all fields.";
        }
        if (!studentId.matches("\\d+")) {
            return "Student ID must contain digits only.";
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            return "Please enter a valid email address.";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }
        if (!password.equals(confirm)) {
            return "Passwords do not match.";
        }
        return null;
    }

    private void showError(String message) {
        messageLabel.getStyleClass().setAll("label", "error");
        messageLabel.setText(message);
        messageLabel.setManaged(true);
        messageLabel.setVisible(true);
    }
}
