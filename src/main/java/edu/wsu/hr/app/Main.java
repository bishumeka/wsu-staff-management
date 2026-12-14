package edu.wsu.hr.app;

import edu.wsu.hr.util.DBConnection;
import edu.wsu.hr.util.PasswordInitializer;
import edu.wsu.hr.util.SceneSwitcher;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneSwitcher.setPrimaryStage(primaryStage);

        boolean connected = DBConnection.testConnection();
        if (connected) {
            PasswordInitializer.initializeDefaultPasswords();
        }

        // Phase 2 Verification Screen (replaced by login.fxml in Phase 4)
        Label title = new Label("WSU Staff Management (HR) System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1E3A5F;");

        Label status = new Label(connected
            ? "MySQL Connected (wsu_hr_db) & BCrypt Passwords Initialized!"
            : "Database Connection Failed — check src/main/resources/db.properties");
        status.setStyle(connected
            ? "-fx-font-size: 14px; -fx-text-fill: #1B7A3E;"
            : "-fx-font-size: 14px; -fx-text-fill: #C0392B;");

        Label creds = new Label("Seeded Accounts:  admin / admin123   |   staff1 / staff123");
        creds.setStyle("-fx-font-size: 13px; -fx-text-fill: #444444;");

        VBox root = new VBox(14, title, status, creds);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        primaryStage.setTitle("WSU HR System — Environment Check");
        primaryStage.setScene(new Scene(root, 540, 240));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}