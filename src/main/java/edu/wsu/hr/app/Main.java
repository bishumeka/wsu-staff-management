package edu.wsu.hr.app;

import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.DBConnection;
import edu.wsu.hr.util.PasswordInitializer;
import edu.wsu.hr.util.SceneSwitcher;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneSwitcher.setPrimaryStage(primaryStage);

        if (!DBConnection.testConnection()) {
            AlertUtil.showError(
                "Database Connection Error",
                "Unable to connect to MySQL (wsu_hr_db).\nPlease verify MySQL Server is running and check src/main/resources/db.properties."
            );
        } else {
            PasswordInitializer.initializeDefaultPasswords();
        }

        SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
    }

    public static void main(String[] args) {
        launch(args);
    }
}