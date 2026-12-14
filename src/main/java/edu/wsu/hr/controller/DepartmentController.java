package edu.wsu.hr.controller;

import edu.wsu.hr.dao.DepartmentDAO;
import edu.wsu.hr.model.Department;
import edu.wsu.hr.model.User;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import edu.wsu.hr.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class DepartmentController {

    @FXML private Label lblUserBadge;
    @FXML private TextField txtCode;
    @FXML private TextField txtName;
    @FXML private TextField txtLocation;
    @FXML private Button btnDelete;
    @FXML private TextField txtSearch;

    @FXML private TableView<Department> tblDepartments;
    @FXML private TableColumn<Department, Integer> colId;
    @FXML private TableColumn<Department, String> colCode;
    @FXML private TableColumn<Department, String> colName;
    @FXML private TableColumn<Department, String> colLocation;

    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private Department selectedDepartment;

    @FXML
    public void initialize() {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
            return;
        }

        lblUserBadge.setText("Signed in: " + current.getUsername() + " (" + current.getRole() + ")");
        boolean isAdmin = current.isAdmin();
        btnDelete.setVisible(isAdmin);
        btnDelete.setManaged(isAdmin);

        colId.setCellValueFactory(new PropertyValueFactory<>("departmentId"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("departmentCode"));
        colName.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("buildingLocation"));

        loadTable();

        tblDepartments.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedDepartment = newVal;
                txtCode.setText(newVal.getDepartmentCode());
                txtName.setText(newVal.getDepartmentName());
                txtLocation.setText(newVal.getBuildingLocation());
            }
        });
    }

    private void loadTable() {
        try {
            tblDepartments.setItems(FXCollections.observableArrayList(departmentDAO.findAll()));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load departments:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        String code = txtCode.getText() == null ? "" : txtCode.getText().trim().toUpperCase();
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String loc = txtLocation.getText() == null ? "" : txtLocation.getText().trim();

        if (code.isEmpty() || name.isEmpty()) {
            AlertUtil.showWarning("Validation Error", "Department Code and Department Name are required.");
            return;
        }

        try {
            Department dept = new Department(0, code, name, loc);
            if (departmentDAO.insert(dept)) {
                AlertUtil.showInfo("Success", "Department added successfully.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Department", "Department Code or Name already exists.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to save department:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedDepartment == null) {
            AlertUtil.showWarning("No Selection", "Select a department from the table first.");
            return;
        }

        String code = txtCode.getText() == null ? "" : txtCode.getText().trim().toUpperCase();
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String loc = txtLocation.getText() == null ? "" : txtLocation.getText().trim();

        if (code.isEmpty() || name.isEmpty()) {
            AlertUtil.showWarning("Validation Error", "Department Code and Department Name are required.");
            return;
        }

        try {
            selectedDepartment.setDepartmentCode(code);
            selectedDepartment.setDepartmentName(name);
            selectedDepartment.setBuildingLocation(loc);
            if (departmentDAO.update(selectedDepartment)) {
                AlertUtil.showInfo("Updated", "Department updated successfully.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Department", "Department Code or Name already exists.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to update department:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Only Administrators can delete departments.");
            return;
        }
        if (selectedDepartment == null) {
            AlertUtil.showWarning("No Selection", "Select a department from the table to delete.");
            return;
        }
        if (!AlertUtil.showConfirmation("Confirm Delete", "Delete department '" + selectedDepartment.getDepartmentName() + "'?")) {
            return;
        }

        try {
            if (departmentDAO.delete(selectedDepartment.getDepartmentId())) {
                AlertUtil.showInfo("Deleted", "Department removed.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException fk) {
            AlertUtil.showError("Referential Integrity Constraint",
                    "Cannot delete this department because staff members are currently assigned to it.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to delete department:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            tblDepartments.setItems(FXCollections.observableArrayList(departmentDAO.search(txtSearch.getText())));
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        txtSearch.clear();
        loadTable();
    }

    @FXML
    private void handleClear() {
        selectedDepartment = null;
        txtCode.clear();
        txtName.clear();
        txtLocation.clear();
        tblDepartments.getSelectionModel().clearSelection();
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