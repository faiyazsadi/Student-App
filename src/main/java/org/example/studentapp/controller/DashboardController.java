package org.example.studentapp.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.example.studentapp.SceneManager;
import org.example.studentapp.Session;
import org.example.studentapp.db.StudentRepository;
import org.example.studentapp.model.Student;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardController {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    @FXML private Label welcomeLabel;
    @FXML private Label nameLabel;
    @FXML private Label studentIdLabel;
    @FXML private Label emailLabel;
    @FXML private Label departmentLabel;
    @FXML private Label joinedLabel;
    @FXML private Label totalStudentsLabel;
    @FXML private Label deptStudentsLabel;

    @FXML private TextField searchField;
    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> studentIdColumn;
    @FXML private TableColumn<Student, String> nameColumn;
    @FXML private TableColumn<Student, String> emailColumn;
    @FXML private TableColumn<Student, String> departmentColumn;
    @FXML private TableColumn<Student, String> joinedColumn;

    private final StudentRepository repository = new StudentRepository();
    private final ObservableList<Student> students = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        Student me = Session.getCurrentStudent();
        if (me == null) { // not logged in: shouldn't happen, but never show the dashboard anonymously
            SceneManager.show("login-view.fxml", "Login");
            return;
        }

        welcomeLabel.setText("Hello, " + me.name());
        nameLabel.setText(me.name());
        studentIdLabel.setText(me.studentId());
        emailLabel.setText(me.email());
        departmentLabel.setText(me.department());
        joinedLabel.setText(me.createdAt().format(DATE_FORMAT));

        // Tell each column which field of Student to display.
        studentIdColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().studentId()));
        nameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().name()));
        emailColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().email()));
        departmentColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().department()));
        joinedColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().createdAt().format(DATE_FORMAT)));

        // Live search: the table shows only rows matching the search box.
        FilteredList<Student> filtered = new FilteredList<>(students, s -> true);
        searchField.textProperty().addListener((obs, oldText, text) -> {
            String q = text.trim().toLowerCase();
            filtered.setPredicate(s -> q.isEmpty()
                    || s.name().toLowerCase().contains(q)
                    || s.studentId().toLowerCase().contains(q)
                    || s.email().toLowerCase().contains(q)
                    || s.department().toLowerCase().contains(q));
        });
        studentTable.setItems(filtered);

        loadStudents();
    }

    @FXML
    protected void onRefreshButtonClick() {
        loadStudents();
    }

    @FXML
    protected void onLogoutButtonClick() {
        Session.logout();
        SceneManager.show("login-view.fxml", "Login");
    }

    private void loadStudents() {
        try {
            List<Student> all = repository.findAll();
            students.setAll(all);
            String myDept = Session.getCurrentStudent().department();
            totalStudentsLabel.setText(String.valueOf(all.size()));
            deptStudentsLabel.setText(String.valueOf(all.stream().filter(s -> s.department().equals(myDept)).count()));
        } catch (SQLException e) {
            studentTable.setPlaceholder(new Label("Could not load students: " + e.getMessage()));
        }
    }
}
