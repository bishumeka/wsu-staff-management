package edu.wsu.hr.controller;

import edu.wsu.hr.dao.DepartmentDAO;
import edu.wsu.hr.dao.LeaveRequestDAO;
import edu.wsu.hr.dao.StaffDAO;
import edu.wsu.hr.model.User;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import edu.wsu.hr.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;

import java.sql.SQLException;

public class DashboardController {

    @FXML private Label lblUserBadge;
    @FXML private Label lblWelcome;
    @FXML private Label lblRoleInfo;
    @FXML private Label lblTotalStaff;
    @FXML private Label lblActiveStaff;
    @FXML private Label lblOnLeaveStaff;
    @FXML private Label lblPendingLeaves;
    @FXML private Label lblPermissionsDetail;
    @FXML private Button btnUsersNav;
    @FXML private MenuItem menuUsers;

    private final StaffDAO staffDAO = new StaffDAO();
    private final LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    @FXML
    public void initialize() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
            return;
        }

        boolean isAdmin = user.isAdmin();
        lblUserBadge.setText("Signed in: " + user.getUsername() + " (" + user.getRole() + ")");
        lblWelcome.setText("Welcome, " + user.getUsername());
        lblRoleInfo.setText(isAdmin
                ? "Administrator Access — Full CRUD, Leave Approval, User Account Management & Reporting"
                : "Staff Access — View, Register & Update Records, Submit Leave Requests & Export Reports");

        lblPermissionsDetail.setText(isAdmin
                ? "Your ADMIN role grants full privileges across all modules, including deleting records, approving or rejecting leave requests (with automatic staff status updates), and managing user accounts."
                : "Your STAFF role allows viewing, adding, and updating staff/department/position records, submitting leave requests, and exporting reports. Deleting records, approving leaves, and managing user accounts are restricted to Administrators.");

        // Enforce Role-Based Access Control on Admin-only navigation items
        btnUsersNav.setVisible(isAdmin);
        btnUsersNav.setManaged(isAdmin);
        menuUsers.setDisable(!isAdmin);

        loadMetrics();
    }

    private void loadMetrics() {
        try {
            int totalStaff = staffDAO.countAll();
            int activeStaff = staffDAO.countByStatus("ACTIVE");
            int onLeaveStaff = staffDAO.countByStatus("ON_LEAVE");
            int pendingLeaves = leaveDAO.countByStatus("PENDING");
            int deptCount = departmentDAO.findAll().size();

            lblTotalStaff.setText(totalStaff + " (" + deptCount + " Depts)");
            lblActiveStaff.setText(String.valueOf(activeStaff));
            lblOnLeaveStaff.setText(String.valueOf(onLeaveStaff));
            lblPendingLeaves.setText(String.valueOf(pendingLeaves));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load dashboard summary metrics:\n" + e.getMessage());
        }
    }

    @FXML
    private void openDashboard() {
        SceneSwitcher.switchTo("dashboard.fxml", "WSU Staff Management (HR) System — Dashboard", 1180, 720);
    }

    @FXML
    private void openStaff() {
        SceneSwitcher.switchTo("staff.fxml", "WSU HR System — Staff Management", 1220, 750);
    }

    @FXML
    private void openDepartments() {
        SceneSwitcher.switchTo("departments.fxml", "WSU HR System — Department Management", 1120, 680);
    }

    @FXML
    private void openPositions() {
        SceneSwitcher.switchTo("positions.fxml", "WSU HR System — Position Management", 1120, 680);
    }

    @FXML
    private void openLeaves() {
        SceneSwitcher.switchTo("leaves.fxml", "WSU HR System — Leave Management", 1180, 720);
    }

    @FXML
    private void openReports() {
        SceneSwitcher.switchTo("reports.fxml", "WSU HR System — Staff Information Report", 1220, 740);
    }

    @FXML
    private void openUsers() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Only Administrators can manage system user accounts.");
            return;
        }
        SceneSwitcher.switchTo("users.fxml", "WSU HR System — User Account Management", 1120, 680);
    }

    @FXML
    private void handleLogout() {
        if (AlertUtil.showConfirmation("Confirm Logout", "Are you sure you want to log out?")) {
            SessionManager.logout();
            SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
        }
    }

    @FXML
    private void handleExit() {
        if (AlertUtil.showConfirmation("Exit Application", "Close the WSU Staff Management (HR) System?")) {
            Platform.exit();
        }
    }

    @FXML
    private void handleAbout() {
        AlertUtil.showInfo(
            "About WSU Staff Management (HR) System",
            "Wolaita Sodo University — Department of Computer Science\n"
            + "Course: Java Programming (CoSc3053)\n"
            + "Group 7 Mini Project\n"
            + "Stack: JavaFX, FXML, CSS, JDBC, MySQL & BCrypt"
        );
    }
}