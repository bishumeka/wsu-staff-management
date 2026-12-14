package edu.wsu.hr.controller;

import edu.wsu.hr.model.User;
import edu.wsu.hr.service.AuthService;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblStatus;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            lblStatus.setStyle("-fx-text-fill: #B45309; -fx-font-size: 12px;");
            lblStatus.setText("Both username and password are required.");
            AlertUtil.showWarning("Validation Error", "Please enter both your username and password.");
            return;
        }

        try {
            Optional<User> userOpt = authService.authenticate(username, password);
            if (userOpt.isPresent()) {
                SceneSwitcher.switchTo(
                    "dashboard.fxml",
                    "WSU Staff Management (HR) System — Dashboard",
                    1180,
                    720
                );
            } else {
                lblStatus.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 12px;");
                lblStatus.setText("Invalid credentials or disabled account.");
                AlertUtil.showError("Authentication Failed", "Invalid username or password, or your account is inactive.");
                txtPassword.clear();
            }
        } catch (SQLException e) {
            lblStatus.setStyle("-fx-text-fill: #B91C1C; -fx-font-size: 12px;");
            lblStatus.setText("Database error while signing in.");
            AlertUtil.showError("Database Error", "Could not verify credentials against MySQL:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        txtUsername.clear();
        txtPassword.clear();
        lblStatus.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");
        lblStatus.setText("Ready to authenticate.");
        txtUsername.requestFocus();
    }
}