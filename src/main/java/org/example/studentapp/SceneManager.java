package org.example.studentapp;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Switches between screens. It keeps ONE Scene and only swaps its root node,
 * so the window stays full screen when you move between pages
 * (calling stage.setScene() with a new Scene can drop full-screen mode).
 */
public final class SceneManager {
    private static Stage stage;
    private static Scene scene;

    private SceneManager() {
    }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
        scene = new Scene(new javafx.scene.layout.Pane(), 1024, 700);
        scene.getStylesheets().add(SceneManager.class.getResource("styles.css").toExternalForm());
        stage.setScene(scene);
    }

    /** Loads an FXML page from the view folder, shows it, and returns its controller (so you can pass data to it). */
    public static <T> T show(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("view/" + fxml));
            Parent root = loader.load();
            scene.setRoot(root);
            stage.setTitle("Student App - " + title);
            return loader.getController();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load " + fxml, e);
        }
    }
}
