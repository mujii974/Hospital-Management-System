package com.hms;

import com.hms.db.DatabaseManager;
import com.hms.service.AuthService;
import com.hms.session.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.InputEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        DatabaseManager.initialize();
        loadScene("login.fxml", "Hospital Management System - Login");
        stage.setResizable(false);
        stage.show();
    }

    @Override
    public void stop() {
        // Make sure session is cleaned up when window is closed
        if (SessionManager.getInstance().isLoggedIn()) {
            new AuthService().logout();
        }
        DatabaseManager.close();
    }

    public static void loadScene(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxml));
            Parent root = loader.load();
            Scene scene = new Scene(root);

            // Reset session timeout on any mouse or keyboard activity
            scene.addEventFilter(InputEvent.ANY, e -> {
                SessionManager.getInstance().updateActivity();
            });

            primaryStage.setScene(scene);
            primaryStage.setTitle(title);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
