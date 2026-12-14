package edu.wsu.hr.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Utility for loading FXML views and applying the shared CSS stylesheet.
 */
public final class SceneSwitcher {

    private static Stage primaryStage;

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
            Scene scene = new Scene(root, width, height);

            URL cssUrl = SceneSwitcher.class.getResource("/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            AlertUtil.showError("Navigation Error", "Unable to load screen: " + fxmlFileName + "\n" + e.getMessage());
        }
    }
}