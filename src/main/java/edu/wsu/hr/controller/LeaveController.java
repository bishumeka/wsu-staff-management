package edu.wsu.hr.controller;

import edu.wsu.hr.dao.LeaveRequestDAO;
import edu.wsu.hr.dao.StaffDAO;
import edu.wsu.hr.model.LeaveRequest;
import edu.wsu.hr.model.Staff;
import edu.wsu.hr.model.User;
import edu.wsu.hr.service.LeaveService;
import edu.wsu.hr.util.AlertUtil;
import edu.wsu.hr.util.SceneSwitcher;
import edu.wsu.hr.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.time.LocalDate;

public class LeaveController {

    @FXML private Label lblUserBadge;
    @FXML private ComboBox<Staff> cmbStaff;
    @FXML private ComboBox<String> cmbLeaveType;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private TextArea txtReason;

    @FXML private VBox boxAdminReview;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbFilterStatus;

    @FXML private TableView<LeaveRequest> tblLeaves;
    @FXML private TableColumn<LeaveRequest, Integer> colId;
    @FXML private TableColumn<LeaveRequest, String> colCode;
    @FXML private TableColumn<LeaveRequest, String> colStaffName;
    @FXML private TableColumn<LeaveRequest, String> colType;
    @FXML private TableColumn<LeaveRequest, LocalDate> colStart;
    @FXML private TableColumn<LeaveRequest, LocalDate> colEnd;
    @FXML private TableColumn<LeaveRequest, String> colStatus;
    @FXML private TableColumn<LeaveRequest, String> colReviewer;

    private final LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private final StaffDAO staffDAO = new StaffDAO();
    private final LeaveService leaveService = new LeaveService();

    private LeaveRequest selectedLeave;

    @FXML
    public void initialize() {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            SceneSwitcher.switchTo("login.fxml", "WSU Staff Management (HR) System — Login", 920, 580);
            return;
        }

        lblUserBadge.setText("Signed in: " + current.getUsername() + " (" + current.getRole() + ")");

        boolean isAdmin = current.isAdmin();
        boxAdminReview.setVisible(isAdmin);
        boxAdminReview.setManaged(isAdmin);

        cmbLeaveType.setItems(FXCollections.observableArrayList(
                "ANNUAL", "SICK", "MATERNITY", "PATERNITY", "UNPAID", "STUDY"
        ));
        cmbLeaveType.setValue("ANNUAL");

        cmbFilterStatus.setItems(FXCollections.observableArrayList("ALL", "PENDING", "APPROVED", "REJECTED"));
        cmbFilterStatus.setValue("ALL");

        dpStartDate.setValue(LocalDate.now());
        dpEndDate.setValue(LocalDate.now().plusDays(2));

        setupColumns();
        loadStaffCombo(current);
        loadTable();

        tblLeaves.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedLeave = newVal;
        });
    }

    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("leaveId"));
        colCode.setCellValueFactory(new PropertyValueFactory<>("employeeCode"));
        colStaffName.setCellValueFactory(new PropertyValueFactory<>("staffName"));
        colType.setCellValueFactory(new PropertyValueFactory<>("leaveType"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colReviewer.setCellValueFactory(new PropertyValueFactory<>("reviewerUsername"));
    }

    private void loadStaffCombo(User current) {
        try {
            cmbStaff.setItems(FXCollections.observableArrayList(staffDAO.findAll()));
            staffDAO.findByUserId(current.getUserId()).ifPresent(ownProfile -> {
                for (Staff s : cmbStaff.getItems()) {
                    if (s.getStaffId() == ownProfile.getStaffId()) {
                        cmbStaff.setValue(s);
                        break;
                    }
                }
            });
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load staff list:\n" + e.getMessage());
        }
    }

    private void loadTable() {
        try {
            tblLeaves.setItems(FXCollections.observableArrayList(leaveDAO.findAll()));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to load leave requests:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleSubmit() {
        Staff staff = cmbStaff.getValue();
        String type = cmbLeaveType.getValue();
        LocalDate start = dpStartDate.getValue();
        LocalDate end = dpEndDate.getValue();
        String reason = txtReason.getText() == null ? "" : txtReason.getText().trim();

        if (staff == null || type == null || start == null || end == null || reason.isEmpty()) {
            AlertUtil.showWarning("Validation Error", "Please fill in all required leave application fields.");
            return;
        }
        if (end.isBefore(start)) {
            AlertUtil.showWarning("Invalid Date Range", "End date cannot be earlier than start date.");
            return;
        }

        LeaveRequest lr = new LeaveRequest();
        lr.setStaffId(staff.getStaffId());
        lr.setLeaveType(type);
        lr.setStartDate(start);
        lr.setEndDate(end);
        lr.setReason(reason);
        lr.setStatus("PENDING");

        try {
            if (leaveDAO.insert(lr)) {
                AlertUtil.showInfo("Submitted", "Leave request submitted with PENDING status.");
                handleClear();
                loadTable();
            }
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Unable to submit leave request:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleApprove() {
        processReview("APPROVED");
    }

    @FXML
    private void handleReject() {
        processReview("REJECTED");
    }

    private void processReview(String decision) {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Only Administrators can approve or reject leave requests.");
            return;
        }
        if (selectedLeave == null) {
            AlertUtil.showWarning("No Selection", "Select a leave request from the table first.");
            return;
        }
        if (!"PENDING".equalsIgnoreCase(selectedLeave.getStatus())) {
            AlertUtil.showWarning("Already Reviewed", "This leave request has already been " + selectedLeave.getStatus() + ".");
            return;
        }

        try {
            int reviewerId = SessionManager.getCurrentUser().getUserId();
            leaveService.reviewLeaveRequest(selectedLeave.getLeaveId(), selectedLeave.getStaffId(), decision, reviewerId);
            AlertUtil.showInfo("Leave " + decision,
                    "Leave request marked as " + decision + "."
                    + ("APPROVED".equals(decision) ? "\nStaff status automatically updated to ON_LEAVE." : ""));
            selectedLeave = null;
            loadTable();
        } catch (SQLException e) {
            AlertUtil.showError("Transaction Error", "Failed to process leave decision:\n" + e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (!SessionManager.isAdmin()) {
            AlertUtil.showWarning("Access Denied", "Only Administrators can delete leave records.");
            return;
        }
        if (selectedLeave == null) {
            AlertUtil.showWarning("No Selection", "Select a leave request to delete.");
            return;
        }
        if (!AlertUtil.showConfirmation("Confirm Delete", "Delete leave request #" + selectedLeave.getLeaveId() + "?")) {
            return;
        }

        try {
            if (leaveDAO.delete(selectedLeave.getLeaveId())) {
                AlertUtil.showInfo("Deleted", "Leave request deleted.");
                selectedLeave = null;
                loadTable();
            }
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        try {
            tblLeaves.setItems(FXCollections.observableArrayList(
                    leaveDAO.search(txtSearch.getText(), cmbFilterStatus.getValue())
            ));
        } catch (SQLException e) {
            AlertUtil.showError("Search Error", e.getMessage());
        }
    }

    @FXML
    private void handleResetSearch() {
        txtSearch.clear();
        cmbFilterStatus.setValue("ALL");
        loadTable();
    }

    @FXML
    private void handleClear() {
        txtReason.clear();
        dpStartDate.setValue(LocalDate.now());
        dpEndDate.setValue(LocalDate.now().plusDays(2));
        cmbLeaveType.setValue("ANNUAL");
        tblLeaves.getSelectionModel().clearSelection();
        selectedLeave = null;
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