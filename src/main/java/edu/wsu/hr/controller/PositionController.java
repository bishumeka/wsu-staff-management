package edu.wsu.hr.controller;

import edu.wsu.hr.dao.PositionDAO;
import edu.wsu.hr.model.Position;
import edu.wsu.hr.model.User;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import edu.wsu.hr.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class PositionController {

    @FXML private Label lblUserBadge;
    @FXML private TextField txtTitle;
    @FXML private TextField txtBaseSalary;
    @FXML private ComboBox<String> cmbEmploymentType;
    @FXML private TextArea txtDescription;
    @FXML private Button btnDelete;
    @FXML private TextField txtSearch;

    @FXML private TableView<Position> tblPositions;
    @FXML private TableColumn<Position, Integer> colId;
    @FXML private TableColumn<Position, String> colTitle;
    @FXML private TableColumn<Position, String> colType;
    @FXML private TableColumn<Position, BigDecimal> colSalary;
    @FXML private TableColumn<Position, String> colDescription;

    private final PositionDAO positionDAO = new PositionDAO();
    private Position selectedPosition;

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

        cmbEmploymentType.setItems(FXCollections.observableArrayList("ACADEMIC", "ADMINISTRATIVE", "TECHNICAL"));
        cmbEmploymentType.setValue("ACADEMIC");

        colId.setCellValueFactory(new PropertyValueFactory<>("positionId"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("positionTitle"));
        colType.setCellValueFactory(new PropertyValueFactory<>("employmentType"));
        colSalary.setCellValueFactory(new PropertyValueFactory<>("baseSalary"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        loadTable();

        tblPositions.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                selectedPosition = newVal;
                txtTitle.setText(newVal.getPositionTitle());
                txtBaseSalary.setText(newVal.getBaseSalary().toPlainString());
                cmbEmploymentType.setValue(newVal.getEmploymentType());
                txtDescription.setText(newVal.getDescription());
            }
        });
    }

    private void loadTable() {
        try {
            tblPositions.setItems(FXCollections.observableArrayList(positionDAO.findAll()));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load positions:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleSave() {
        Position p = validateForm(0);
        if (p == null) {
            return;
        }

        try {
            if (positionDAO.insert(p)) {
                AlertUtil.showInfo("Success", "Position saved successfully.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Position", "A position with this title already exists.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedPosition == null) {
            AlertUtil.showWarning("No Selection", "Select a position from the table first.");
            return;
        }
        Position p = validateForm(selectedPosition.getPositionId());
        if (p == null) {
            return;
        }

        try {
            if (positionDAO.update(p)) {
                AlertUtil.showInfo("Updated", "Position updated successfully.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Position", "A position with this title already exists.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Only Administrators can delete positions.");
            return;
        }
        if (selectedPosition == null) {
            AlertUtil.showWarning("No Selection", "Select a position from the table to delete.");
            return;
        }
        if (!AlertUtil.showConfirmation("Confirm Delete", "Delete position '" + selectedPosition.getPositionTitle() + "'?")) {
            return;
        }

        try {
            if (positionDAO.delete(selectedPosition.getPositionId())) {
                AlertUtil.showInfo("Deleted", "Position removed.");
                handleClear();
                loadTable();
            }
        } catch (SQLIntegrityConstraintViolationException fk) {
            AlertUtil.showError("Referential Integrity Constraint",
                    "Cannot delete this position because staff members are currently assigned to it.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            tblPositions.setItems(FXCollections.observableArrayList(positionDAO.search(txtSearch.getText())));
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
        selectedPosition = null;
        txtTitle.clear();
        txtBaseSalary.clear();
        cmbEmploymentType.setValue("ACADEMIC");
        txtDescription.clear();
        tblPositions.getSelectionModel().clearSelection();
    }

    private Position validateForm(int id) {
        String title = txtTitle.getText() == null ? "" : txtTitle.getText().trim();
        String salaryStr = txtBaseSalary.getText() == null ? "" : txtBaseSalary.getText().trim();
        String type = cmbEmploymentType.getValue();
        String desc = txtDescription.getText() == null ? "" : txtDescription.getText().trim();

        if (title.isEmpty() || salaryStr.isEmpty() || type == null) {
            AlertUtil.showWarning("Validation Error", "Position Title, Base Salary, and Employment Type are required.");
            return null;
        }

        BigDecimal salary;
        try {
            salary = new BigDecimal(salaryStr);
            if (salary.compareTo(BigDecimal.ZERO) <= 0) {
                AlertUtil.showWarning("Invalid Salary", "Base salary must be greater than zero.");
                return null;
            }
        } catch (NumberFormatException ex) {
            AlertUtil.showWarning("Invalid Salary", "Enter a valid numeric base salary.");
            return null;
        }

        return new Position(id, title, salary, type, desc);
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