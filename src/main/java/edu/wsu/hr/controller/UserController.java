package edu.wsu.hr.controller;

import edu.wsu.hr.dao.UserDAO;
import edu.wsu.hr.model.User;
import edu.wsu.hr.service.AuthService;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import edu.wsu.hr.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class UserController {

    @FXML private Label lblUserBadge;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRole;
    @FXML private CheckBox chkActive;
    @FXML private PasswordField txtNewPassword;

    @FXML private TableView<User> tblUsers;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, Boolean> colActive;

    private final UserDAO userDAO = new UserDAO();
    private final AuthService authService = new AuthService();
    private User selectedUser;

    @FXML
    public void initialize() {
        User current = SessionManager.getCurrentUser();
        if (current == null || !current.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Administrator privileges are required for User Management.");
            SceneSwitcher.switchTo("dashboard.fxml", "WSU Staff Management (HR) System — Dashboard", 1180, 720);
            return;
        }

        lblUserBadge.setText("Signed in: " + current.getUsername() + " (" + current.getRole() + ")");

        cmbRole.setItems(FXCollections.observableArrayList("STAFF", "ADMIN"));
        cmbRole.setValue("STAFF");

        colId.setCellValueFactory(new PropertyValueFactory<>("userId"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colActive.setCellValueFactory(new PropertyValueFactory<>("active"));

        loadTable();

        tblUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedUser = newVal;
                txtUsername.setText(newVal.getUsername());
                cmbRole.setValue(newVal.getRole());
                chkActive.setSelected(newVal.isActive());
                txtPassword.clear();
            }
        });
    }

    private void loadTable() {
        try {
            tblUsers.setItems(FXCollections.observableArrayList(userDAO.findAll()));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load user accounts:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleCreate() {
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String password = txtPassword.getText() == null ? "" : txtPassword.getText();
        String role = cmbRole.getValue();

        if (username.isEmpty() || password.length() < 4 || role == null) {
            AlertUtil.showWarning("Validation Error", "Enter a username, role, and a password of at least 4 characters.");
            return;
        }

        try {
            if (authService.createUserAccount(username, password, role, chkActive.isSelected())) {
                AlertUtil.showInfo("Created", "User account '" + username + "' created with BCrypt password hash.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Username", "That username is already taken.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedUser == null) {
            AlertUtil.showWarning("No Selection", "Select a user from the table first.");
            return;
        }
        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        if (username.isEmpty()) {
            AlertUtil.showWarning("Validation Error", "Username cannot be empty.");
            return;
        }

        try {
            selectedUser.setUsername(username);
            selectedUser.setRole(cmbRole.getValue());
            selectedUser.setActive(chkActive.isSelected());
            if (userDAO.update(selectedUser)) {
                AlertUtil.showInfo("Updated", "User account updated.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Username", "That username is already taken.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleResetPassword() {
        if (selectedUser == null) {
            AlertUtil.showWarning("No Selection", "Select a user from the table first.");
            return;
        }
        String newPass = txtNewPassword.getText() == null ? "" : txtNewPassword.getText();
        if (newPass.length() < 4) {
            AlertUtil.showWarning("Validation Error", "New password must be at least 4 characters.");
            return;
        }

        try {
            if (authService.resetPassword(selectedUser.getUserId(), newPass)) {
                AlertUtil.showInfo("Password Reset", "Password updated with a new BCrypt hash for '" + selectedUser.getUsername() + "'.");
                txtNewPassword.clear();
            }
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedUser == null) {
            AlertUtil.showWarning("No Selection", "Select a user account to delete.");
            return;
        }
        if (selectedUser.getUserId() == SessionManager.getCurrentUser().getUserId()) {
            AlertUtil.showWarning("Action Blocked", "You cannot delete your own currently logged-in account.");
            return;
        }
        if (!AlertUtil.showConfirmation("Confirm Delete", "Delete user account '" + selectedUser.getUsername() + "'?")) {
            return;
        }

        try {
            if (userDAO.delete(selectedUser.getUserId())) {
                AlertUtil.showInfo("Deleted", "User account deleted.");
                handleClear();
                loadTable();
            }
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        selectedUser = null;
        txtUsername.clear();
        txtPassword.clear();
        txtNewPassword.clear();
        cmbRole.setValue("STAFF");
        chkActive.setSelected(true);
        tblUsers.getSelectionModel().clearSelection();
    }

    @FXML
    private void backToDashboard() {
        SceneSwitcher.switchTo("dashboard.fxml", "WSU Staff Management (HR) System — Dashboard", 1180, 720);
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
    }
}