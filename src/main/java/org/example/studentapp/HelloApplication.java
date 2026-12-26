package org.example.studentapp;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.studentapp.db.Database;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        Database.initialize();

        SceneManager.init(stage);
        SceneManager.show("login-view.fxml", "Login");

        stage.setMaximized(true);   // if the user presses Esc to leave full screen, keep a maximized window
        stage.setFullScreen(true);
        stage.setFullScreenExitHint("Press Esc to exit full screen");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
