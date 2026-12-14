package edu.wsu.hr.dao;

import edu.wsu.hr.model.LeaveRequest;
import edu.wsu.hr.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LeaveRequestDAO implements GenericDAO<LeaveRequest> {

    private static final String BASE_SELECT = """
        SELECT lr.*, s.employee_code, CONCAT(s.first_name, ' ', s.last_name) AS staff_name, u.username AS reviewer_username
        FROM leave_requests lr
        JOIN staff s      ON lr.staff_id = s.staff_id
        LEFT JOIN users u ON lr.reviewed_by = u.user_id
        """;

    @Override
    public boolean insert(LeaveRequest lr) throws SQLException {
        String sql = "INSERT INTO leave_requests (staff_id, leave_type, start_date, end_date, reason, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lr.getStaffId());
            ps.setString(2, lr.getLeaveType());
            ps.setDate(3, Date.valueOf(lr.getStartDate()));
            ps.setDate(4, Date.valueOf(lr.getEndDate()));
            ps.setString(5, lr.getReason());
            ps.setString(6, lr.getStatus() == null ? "PENDING" : lr.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<LeaveRequest> findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE lr.leave_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<LeaveRequest> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY lr.requested_at DESC";
        List<LeaveRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<LeaveRequest> search(String keyword, String statusFilter) throws SQLException {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        boolean filterStatus = statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter);

        String sql = BASE_SELECT + """
             WHERE (s.employee_code LIKE ? OR s.first_name LIKE ? OR s.last_name LIKE ? OR lr.leave_type LIKE ?)
            """ + (filterStatus ? " AND lr.status = ? " : "") + " ORDER BY lr.requested_at DESC";

        List<LeaveRequest> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pattern);
            }
            if (filterStatus) {
                ps.setString(5, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public boolean update(LeaveRequest lr) throws SQLException {
        String sql = "UPDATE leave_requests SET staff_id = ?, leave_type = ?, start_date = ?, end_date = ?, reason = ?, status = ? WHERE leave_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lr.getStaffId());
            ps.setString(2, lr.getLeaveType());
            ps.setDate(3, Date.valueOf(lr.getStartDate()));
            ps.setDate(4, Date.valueOf(lr.getEndDate()));
            ps.setString(5, lr.getReason());
            ps.setString(6, lr.getStatus());
            ps.setInt(7, lr.getLeaveId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatusWithConnection(int leaveId, String status, int reviewerUserId, Connection conn) throws SQLException {
        String sql = "UPDATE leave_requests SET status = ?, reviewed_by = ? WHERE leave_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, reviewerUserId);
            ps.setInt(3, leaveId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM leave_requests WHERE leave_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM leave_requests WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private LeaveRequest mapRow(ResultSet rs) throws SQLException {
        LeaveRequest lr = new LeaveRequest();
        lr.setLeaveId(rs.getInt("leave_id"));
        lr.setStaffId(rs.getInt("staff_id"));
        lr.setLeaveType(rs.getString("leave_type"));
        Date start = rs.getDate("start_date");
        if (start != null) {
            lr.setStartDate(start.toLocalDate());
        }
        Date end = rs.getDate("end_date");
        if (end != null) {
            lr.setEndDate(end.toLocalDate());
        }
        lr.setReason(rs.getString("reason"));
        lr.setStatus(rs.getString("status"));
        int rev = rs.getInt("reviewed_by");
        lr.setReviewedBy(rs.wasNull() ? null : rev);
        Timestamp ts = rs.getTimestamp("requested_at");
        if (ts != null) {
            lr.setRequestedAt(ts.toLocalDateTime());
        }
        lr.setEmployeeCode(rs.getString("employee_code"));
        lr.setStaffName(rs.getString("staff_name"));
        lr.setReviewerUsername(rs.getString("reviewer_username"));
        return lr;
    }
}