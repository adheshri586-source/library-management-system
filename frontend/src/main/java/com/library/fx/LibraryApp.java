package com.library.fx;

import com.library.fx.util.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class LibraryApp extends Application {
    @Override
    public void start(Stage stage) {
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        SceneNavigator.init(stage);
        SceneNavigator.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
