package com.library.fx.util;

import com.library.fx.LibraryApp;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public final class SceneNavigator {
    private static Stage primaryStage;

    private SceneNavigator() {}

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static void showLogin() {
        loadRootScene("/fxml/login.fxml", "Library Management System - Sign In", 960, 640);
    }

    public static void showMainLayout() {
        loadRootScene("/fxml/main_layout.fxml", "Library Management System", 1280, 820);
    }

    private static void loadRootScene(String fxmlPath, String title, int width, int height) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(LibraryApp.class.getResource(fxmlPath)));
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(Objects.requireNonNull(LibraryApp.class.getResource("/css/styles.css")).toExternalForm());
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error", "Failed to load screen: " + e.getMessage());
        }
    }
}
