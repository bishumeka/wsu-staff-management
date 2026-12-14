package edu.wsu.hr.controller;

import edu.wsu.hr.dao.DepartmentDAO;
import edu.wsu.hr.dao.PositionDAO;
import edu.wsu.hr.dao.StaffDAO;
import edu.wsu.hr.model.Department;
import edu.wsu.hr.model.Position;
import edu.wsu.hr.model.Staff;
import edu.wsu.hr.model.User;
import edu.wsu.hr.service.StaffService;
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
import java.time.LocalDate;
import java.util.List;

public class StaffController {

    @FXML private Label lblUserBadge;
    @FXML private TextField txtEmployeeCode;
    @FXML private TextField txtFirstName;
    @FXML private TextField txtLastName;
    @FXML private RadioButton rbMale;
    @FXML private RadioButton rbFemale;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private ComboBox<Department> cmbDepartment;
    @FXML private ComboBox<Position> cmbPosition;
    @FXML private DatePicker dpHireDate;
    @FXML private TextField txtSalary;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private CheckBox chkCreateAccount;
    @FXML private TextField txtNewUsername;
    @FXML private PasswordField txtNewPassword;
    @FXML private ComboBox<String> cmbNewRole;

    @FXML private Button btnDelete;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbFilterStatus;

    @FXML private TableView<Staff> tblStaff;
    @FXML private TableColumn<Staff, String> colCode;
    @FXML private TableColumn<Staff, String> colName;
    @FXML private TableColumn<Staff, String> colGender;
    @FXML private TableColumn<Staff, String> colDept;
    @FXML private TableColumn<Staff, String> colPos;
    @FXML private TableColumn<Staff, String> colPhone;
    @FXML private TableColumn<Staff, BigDecimal> colSalary;
    @FXML private TableColumn<Staff, String> colStatus;
    @FXML private TableColumn<Staff, String> colAccount;

    private final StaffDAO staffDAO = new StaffDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final PositionDAO positionDAO = new PositionDAO();
    private final StaffService staffService = new StaffService();

    private Staff selectedStaff;

    @FXML
    public void initialize() {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
            return;
        }

        lblUserBadge.setText("Signed in: " + current.getUsername() + " (" + current.getRole() + ")");

        // Role-Based Access Control: Only ADMIN can delete staff records
        boolean isAdmin = current.isAdmin();
        btnDelete.setVisible(isAdmin);
        btnDelete.setManaged(isAdmin);

        cmbStatus.setItems(FXCollections.observableArrayList("ACTIVE", "ON_LEAVE", "INACTIVE"));
        cmbStatus.setValue("ACTIVE");

        cmbFilterStatus.setItems(FXCollections.observableArrayList("ALL", "ACTIVE", "ON_LEAVE", "INACTIVE"));
        cmbFilterStatus.setValue("ALL");

        cmbNewRole.setItems(FXCollections.observableArrayList("STAFF", "ADMIN"));
        cmbNewRole.setValue("STAFF");

        dpHireDate.setValue(LocalDate.now());

        // Auto-suggest base salary when choosing a position if salary box is blank
        cmbPosition.setOnAction(e -> {
            Position chosen = cmbPosition.getValue();
            if (chosen != null && (txtSalary.getText() == null || txtSalary.getText().isBlank())) {
                txtSalary.setText(chosen.getBaseSalary().toPlainString());
            }
        });

        setupColumns();
        loadDropdowns();
        loadStaffTable();

        tblStaff.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateForm(newVal);
            }
        });
    }

    private void setupColumns() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("employeeCode"));
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colDept.setCellValueFactory(new PropertyValueFactory<>("departmentName"));
        colPos.setCellValueFactory(new PropertyValueFactory<>("positionTitle"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colSalary.setCellValueFactory(new PropertyValueFactory<>("salary"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colAccount.setCellValueFactory(new PropertyValueFactory<>("username"));
    }

    private void loadDropdowns() {
        try {
            cmbDepartment.setItems(FXCollections.observableArrayList(departmentDAO.findAll()));
            cmbPosition.setItems(FXCollections.observableArrayList(positionDAO.findAll()));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load departments and positions:\n" + e.getMessage());
        }
    }

    private void loadStaffTable() {
        try {
            List<Staff> list = staffDAO.findAll();
            tblStaff.setItems(FXCollections.observableArrayList(list));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load staff records:\n" + e.getMessage());
        }
    }

    private void populateForm(Staff s) {
        selectedStaff = s;
        txtEmployeeCode.setText(s.getEmployeeCode());
        txtFirstName.setText(s.getFirstName());
        txtLastName.setText(s.getLastName());
        if ("FEMALE".equalsIgnoreCase(s.getGender())) {
            rbFemale.setSelected(true);
        } else {
            rbMale.setSelected(true);
        }
        txtEmail.setText(s.getEmail());
        txtPhone.setText(s.getPhone());
        dpHireDate.setValue(s.getHireDate());
        txtSalary.setText(s.getSalary() != null ? s.getSalary().toPlainString() : "");
        cmbStatus.setValue(s.getStatus());

        for (Department d : cmbDepartment.getItems()) {
            if (d.getDepartmentId() == s.getDepartmentId()) {
                cmbDepartment.setValue(d);
                break;
            }
        }
        for (Position p : cmbPosition.getItems()) {
            if (p.getPositionId() == s.getPositionId()) {
                cmbPosition.setValue(p);
                break;
            }
        }

        chkCreateAccount.setSelected(false);
        chkCreateAccount.setDisable(true);
        toggleAccountFields();
    }

    @FXML
    private void toggleAccountFields() {
        boolean enabled = chkCreateAccount.isSelected() && !chkCreateAccount.isDisabled();
        txtNewUsername.setDisable(!enabled);
        txtNewPassword.setDisable(!enabled);
        cmbNewRole.setDisable(!enabled);
        if (!enabled) {
            txtNewUsername.clear();
            txtNewPassword.clear();
        }
    }

    @FXML
    private void handleSave() {
        Staff staff = buildStaffFromForm();
        if (staff == null) {
            return;
        }

        String newUser = null;
        String newPass = null;
        String newRole = null;

        if (chkCreateAccount.isSelected()) {
            newUser = txtNewUsername.getText() == null ? "" : txtNewUsername.getText().trim();
            newPass = txtNewPassword.getText() == null ? "" : txtNewPassword.getText();
            newRole = cmbNewRole.getValue();

            if (newUser.isEmpty() || newPass.length() < 4) {
                AlertUtil.showWarning("Account Validation", "Enter a username and a password of at least 4 characters.");
                return;
            }
        }

        try {
            staffService.registerStaffWithOptionalAccount(staff, newUser, newPass, newRole);
            AlertUtil.showInfo("Success", "Staff record saved successfully"
                    + (newUser != null ? " along with login account '" + newUser + "'." : "."));
            handleClear();
            loadStaffTable();
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Record", "Employee Code, Email, Phone, or Username already exists in the database.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to save staff record:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedStaff == null) {
            AlertUtil.showWarning("No Selection", "Select a staff row from the table before updating.");
            return;
        }

        Staff updated = buildStaffFromForm();
        if (updated == null) {
            return;
        }
        updated.setStaffId(selectedStaff.getStaffId());
        updated.setUserId(selectedStaff.getUserId());

        try {
            if (staffDAO.update(updated)) {
                AlertUtil.showInfo("Updated", "Staff record updated successfully.");
                handleClear();
                loadStaffTable();
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            AlertUtil.showError("Duplicate Record", "Employee Code, Email, or Phone conflicts with another staff member.");
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to update staff record:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Only Administrators can delete staff records.");
            return;
        }
        if (selectedStaff == null) {
            AlertUtil.showWarning("No Selection", "Select a staff record from the table to delete.");
            return;
        }
        if (!AlertUtil.showConfirmation("Confirm Delete",
                "Delete staff record " + selectedStaff.getEmployeeCode() + " (" + selectedStaff.getFullName() + ")?")) {
            return;
        }

        try {
            if (staffDAO.delete(selectedStaff.getStaffId())) {
                AlertUtil.showInfo("Deleted", "Staff record removed.");
                handleClear();
                loadStaffTable();
            }
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to delete staff record:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            List<Staff> results = staffDAO.search(txtSearch.getText(), cmbFilterStatus.getValue());
            tblStaff.setItems(FXCollections.observableArrayList(results));
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", "Unable to search staff records:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        txtSearch.clear();
        cmbFilterStatus.setValue("ALL");
        loadStaffTable();
    }

    @FXML
    private void handleClear() {
        selectedStaff = null;
        txtEmployeeCode.clear();
        txtFirstName.clear();
        txtLastName.clear();
        rbMale.setSelected(true);
        txtEmail.clear();
        txtPhone.clear();
        cmbDepartment.setValue(null);
        cmbPosition.setValue(null);
        dpHireDate.setValue(LocalDate.now());
        txtSalary.clear();
        cmbStatus.setValue("ACTIVE");
        chkCreateAccount.setDisable(false);
        chkCreateAccount.setSelected(false);
        toggleAccountFields();
        tblStaff.getSelectionModel().clearSelection();
    }

    private Staff buildStaffFromForm() {
        String code = txtEmployeeCode.getText() == null ? "" : txtEmployeeCode.getText().trim();
        String first = txtFirstName.getText() == null ? "" : txtFirstName.getText().trim();
        String last = txtLastName.getText() == null ? "" : txtLastName.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String phone = txtPhone.getText() == null ? "" : txtPhone.getText().trim();
        Department dept = cmbDepartment.getValue();
        Position pos = cmbPosition.getValue();
        LocalDate hireDate = dpHireDate.getValue();
        String salaryText = txtSalary.getText() == null ? "" : txtSalary.getText().trim();
        String status = cmbStatus.getValue();

        if (code.isEmpty() || first.isEmpty() || last.isEmpty() || email.isEmpty() || phone.isEmpty()
                || dept == null || pos == null || hireDate == null || salaryText.isEmpty() || status == null) {
            AlertUtil.showWarning("Missing Fields", "Please fill in all required fields marked with *.");
            return null;
        }

        if (!email.contains("@") || !email.contains(".")) {
            AlertUtil.showWarning("Invalid Email", "Please enter a valid email address.");
            return null;
        }

        BigDecimal salary;
        try {
            salary = new BigDecimal(salaryText);
            if (salary.compareTo(BigDecimal.ZERO) <= 0) {
                AlertUtil.showWarning("Invalid Salary", "Salary must be greater than zero.");
                return null;
            }
        } catch (NumberFormatException ex) {
            AlertUtil.showWarning("Invalid Salary", "Enter a valid numeric salary (e.g., 18500.00).");
            return null;
        }

        Staff s = new Staff();
        s.setEmployeeCode(code);
        s.setFirstName(first);
        s.setLastName(last);
        s.setGender(rbFemale.isSelected() ? "FEMALE" : "MALE");
        s.setEmail(email);
        s.setPhone(phone);
        s.setDepartmentId(dept.getDepartmentId());
        s.setPositionId(pos.getPositionId());
        s.setHireDate(hireDate);
        s.setSalary(salary);
        s.setStatus(status);
        return s;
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