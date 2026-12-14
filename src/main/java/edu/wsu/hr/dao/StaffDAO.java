package edu.wsu.hr.dao;

import edu.wsu.hr.model.Staff;
import edu.wsu.hr.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StaffDAO implements GenericDAO<Staff> {

    private static final String BASE_SELECT = """
        SELECT s.*, d.department_name, p.position_title, u.username
        FROM staff s
        JOIN departments d ON s.department_id = d.department_id
        JOIN positions p   ON s.position_id = p.position_id
        LEFT JOIN users u  ON s.user_id = u.user_id
        """;

    @Override
    public boolean insert(Staff staff) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return insertWithConnection(staff, conn);
        }
    }

    /**
     * Inserts a staff record using a caller-supplied Connection (supports multi-table transactions).
     */
    public boolean insertWithConnection(Staff staff, Connection conn) throws SQLException {
        String sql = """
            INSERT INTO staff
            (employee_code, user_id, first_name, last_name, gender, email, phone, department_id, position_id, hire_date, salary, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getEmployeeCode());
            if (staff.getUserId() != null) {
                ps.setInt(2, staff.getUserId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, staff.getFirstName());
            ps.setString(4, staff.getLastName());
            ps.setString(5, staff.getGender());
            ps.setString(6, staff.getEmail());
            ps.setString(7, staff.getPhone());
            ps.setInt(8, staff.getDepartmentId());
            ps.setInt(9, staff.getPositionId());
            ps.setDate(10, Date.valueOf(staff.getHireDate()));
            ps.setBigDecimal(11, staff.getSalary());
            ps.setString(12, staff.getStatus());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Staff> findById(int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE s.staff_id = ?";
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

    public Optional<Staff> findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + " WHERE s.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Staff> findAll() throws SQLException {
        String sql = BASE_SELECT + " ORDER BY s.employee_code ASC";
        List<Staff> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Staff> search(String keyword, String statusFilter) throws SQLException {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        boolean filterStatus = statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter);

        String sql = BASE_SELECT + """
             WHERE (s.employee_code LIKE ? OR s.first_name LIKE ? OR s.last_name LIKE ?
                    OR s.email LIKE ? OR d.department_name LIKE ? OR p.position_title LIKE ?)
            """ + (filterStatus ? " AND s.status = ? " : "") + " ORDER BY s.employee_code ASC";

        List<Staff> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 6; i++) {
                ps.setString(i, pattern);
            }
            if (filterStatus) {
                ps.setString(7, statusFilter);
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
    public boolean update(Staff staff) throws SQLException {
        String sql = """
            UPDATE staff SET
                employee_code = ?, user_id = ?, first_name = ?, last_name = ?, gender = ?,
                email = ?, phone = ?, department_id = ?, position_id = ?, hire_date = ?, salary = ?, status = ?
            WHERE staff_id = ?
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getEmployeeCode());
            if (staff.getUserId() != null) {
                ps.setInt(2, staff.getUserId());
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, staff.getFirstName());
            ps.setString(4, staff.getLastName());
            ps.setString(5, staff.getGender());
            ps.setString(6, staff.getEmail());
            ps.setString(7, staff.getPhone());
            ps.setInt(8, staff.getDepartmentId());
            ps.setInt(9, staff.getPositionId());
            ps.setDate(10, Date.valueOf(staff.getHireDate()));
            ps.setBigDecimal(11, staff.getSalary());
            ps.setString(12, staff.getStatus());
            ps.setInt(13, staff.getStaffId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStatusWithConnection(int staffId, String status, Connection conn) throws SQLException {
        String sql = "UPDATE staff SET status = ? WHERE staff_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, staffId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM staff WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM staff";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM staff WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Staff mapRow(ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setStaffId(rs.getInt("staff_id"));
        s.setEmployeeCode(rs.getString("employee_code"));
        int uid = rs.getInt("user_id");
        s.setUserId(rs.wasNull() ? null : uid);
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setGender(rs.getString("gender"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setDepartmentId(rs.getInt("department_id"));
        s.setPositionId(rs.getInt("position_id"));
        Date hire = rs.getDate("hire_date");
        if (hire != null) {
            s.setHireDate(hire.toLocalDate());
        }
        s.setSalary(rs.getBigDecimal("salary"));
        s.setStatus(rs.getString("status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            s.setCreatedAt(ts.toLocalDateTime());
        }
        s.setDepartmentName(rs.getString("department_name"));
        s.setPositionTitle(rs.getString("position_title"));
        s.setUsername(rs.getString("username"));
        return s;
    }
}