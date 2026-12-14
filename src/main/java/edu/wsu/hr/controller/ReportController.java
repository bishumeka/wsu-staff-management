package edu.wsu.hr.controller;

import edu.wsu.hr.dao.DepartmentDAO;
import edu.wsu.hr.dao.StaffDAO;
import edu.wsu.hr.model.Department;
import edu.wsu.hr.model.Staff;
import edu.wsu.hr.model.User;
import edu.wsu.hr.report.ReportGenerator;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import edu.wsu.hr.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReportController {

    @FXML private Label lblUserBadge;
    @FXML private ComboBox<Department> cmbDepartment;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private TextField txtKeyword;
    @FXML private Label lblRecordCount;
    @FXML private Label lblTotalPayroll;

    @FXML private TableView<Staff> tblReport;
    @FXML private TableColumn<Staff, String> colCode;
    @FXML private TableColumn<Staff, String> colName;
    @FXML private TableColumn<Staff, String> colGender;
    @FXML private TableColumn<Staff, String> colEmail;
    @FXML private TableColumn<Staff, String> colDept;
    @FXML private TableColumn<Staff, String> colPos;
    @FXML private TableColumn<Staff, LocalDate> colHireDate;
    @FXML private TableColumn<Staff, BigDecimal> colSalary;
    @FXML private TableColumn<Staff, String> colStatus;

    private final StaffDAO staffDAO = new StaffDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final ReportGenerator reportGenerator = new ReportGenerator();

    private List<Staff> currentReportRows = List.of();

    @FXML
    public void initialize() {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
            return;
        }

        lblUserBadge.setText("Signed in: " + current.getUsername() + " (" + current.getRole() + ")");

        cmbStatus.setItems(FXCollections.observableArrayList("ALL", "ACTIVE", "ON_LEAVE", "INACTIVE"));
        cmbStatus.setValue("ALL");

        setupColumns();
        loadDepartments();
        handleFilter();
    }

    private void setupColumns() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("employeeCode"));
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDept.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
        colPos.setCellValueFactory(new PropertyValueFactory<>("positionTitle"));
        colHireDate.setCellValueFactory(new PropertyValueFactory<>("hireDate"));
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void loadDepartments() {
        try {
            Department allOption = new Department(0, "ALL", "All Departments", "");
            List<Department> depts = departmentDAO.findAll();
            depts.add(0, allOption);
            cmbDepartment.setItems(FXCollections.observableArrayList(depts));
            cmbDepartment.setValue(allOption);
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load departments:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleFilter() {
        try {
            List<Staff> results = staffDAO.search(txtKeyword.getText(), cmbStatus.getValue());
            Department selectedDept = cmbDepartment.getValue();
            if (selectedDept != null && selectedDept.getDepartmentId() != 0) {
                int targetDeptId = selectedDept.getDepartmentId();
                results = results.stream()
                        .filter(s -> s.getDepartmentId() == targetDeptId)
                        .collect(Collectors.toList());
            }

            currentReportRows = results;
            tblReport.setItems(FXCollections.observableArrayList(results));
            updateSummary(results);
        } catch (SQLException e) {
            AlertUtil.showError("Report Error", "Unable to generate report preview:\n" + e.getMessage());
        }
    }

    private void updateSummary(List<Staff> rows) {
        BigDecimal total = BigDecimal.ZERO;
        for (Staff s : rows) {
            if (s.getSalary() != null) {
                total = total.add(s.getSalary());
            }
        }
        lblRecordCount.setText("Total Staff: " + rows.size());
        lblTotalPayroll.setText("Total Monthly Payroll: " + total.toPlainString() + " ETB");
    }

    @FXML
    private void handleReset() {
        if (!cmbDepartment.getItems().isEmpty()) {
            cmbDepartment.setValue(cmbDepartment.getItems().get(0));
        }
        cmbStatus.setValue("ALL");
        txtKeyword.clear();
        handleFilter();
    }

    @FXML
    private void handleExportCsv() {
        exportReport("CSV Files", "*.csv", "WSU_Staff_Information_Report.csv", true);
    }

    @FXML
    private void handleExportTxt() {
        exportReport("Text Files", "*.txt", "WSU_Staff_Information_Report.txt", false);
    }

    private void exportReport(String filterLabel, String extensionPattern, String defaultFileName, boolean csv) {
        if (currentReportRows.isEmpty()) {
            AlertUtil.showWarning("No Data", "There are no staff records in the current report view to export.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Staff Information Report");
        chooser.setInitialFileName(defaultFileName);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterLabel, extensionPattern));

        File defaultDir = new File("exports");
        if (defaultDir.exists() && defaultDir.isDirectory()) {
            chooser.setInitialDirectory(defaultDir);
        }

        File target = chooser.showSaveDialog(SceneSwitcher.getPrimaryStage());
        if (target == null) {
            return;
        }

        String deptFilter = cmbDepartment.getValue() != null ? cmbDepartment.getValue().getDepartmentName() : "All Departments";
        String statusFilter = cmbStatus.getValue() != null ? cmbStatus.getValue() : "ALL";
        String summary = "Department=" + deptFilter + ", Status=" + statusFilter;

        try {
            if (csv) {
                reportGenerator.exportStaffReportToCsv(currentReportRows, target, summary);
            } else {
                reportGenerator.exportStaffReportToTxt(currentReportRows, target, summary);
            }
            AlertUtil.showInfo("Report Exported", "Report saved successfully to:\n" + target.getAbsolutePath());
        } catch (IOException e) {
            AlertUtil.showError("Export Failed", "Unable to write report file:\n" + e.getMessage());
        }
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