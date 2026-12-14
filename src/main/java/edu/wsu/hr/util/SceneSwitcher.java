package edu.wsu.hr.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Utility for loading FXML views while preserving the user's window size and maximized state.
 */
public final class SceneSwitcher {

    private static Stage primaryStage;
    private static boolean onLoginScreen = true;

    private SceneSwitcher() {
    }

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void switchTo(String fxmlFileName, String title, double width, double height) {
        try {
            URL fxmlUrl = SceneSwitcher.class.getResource("/fxml/" + fxmlFileName);
            if (fxmlUrl == null) {
                throw new IOException("FXML file not found: /fxml/" + fxmlFileName);
            }

            Parent root = FXMLLoader.load(fxmlUrl);
            boolean isLogin = "login.fxml".equalsIgnoreCase(fxmlFileName);

            if (isLogin) {
                if (primaryStage.isMaximized()) {
                    primaryStage.setMaximized(false);
                }
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(540);
                applyNewScene(root, width, height);
                primaryStage.centerOnScreen();
                onLoginScreen = true;
            } else if (onLoginScreen || primaryStage.getScene() == null) {
                // Entering the main workspace from Login: set initial workspace size once
                primaryStage.setMinWidth(1080);
                primaryStage.setMinHeight(660);
                applyNewScene(root, width, height);
                primaryStage.centerOnScreen();
                onLoginScreen = false;
            } else {
                // Navigating inside the workspace: swap root only so maximized/custom size stays fixed
                primaryStage.getScene().setRoot(root);
            }

            primaryStage.setTitle(title);
            if (!primaryStage.isShowing()) {
                primaryStage.show();
            }
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error", "Unable to load screen: " + fxmlFileName + "\n" + e.getMessage());
        }
    }

    private static void applyNewScene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        URL cssUrl = SceneSwitcher.class.getResource("/css/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
        primaryStage.setScene(scene);
    }
}