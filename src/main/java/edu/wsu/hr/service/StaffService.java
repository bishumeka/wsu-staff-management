package edu.wsu.hr.service;

import edu.wsu.hr.dao.StaffDAO;
import edu.wsu.hr.dao.UserDAO;
import edu.wsu.hr.model.Staff;
import edu.wsu.hr.model.User;
import edu.wsu.hr.util.DBConnection;
import edu.wsu.hr.util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;

public class StaffService {

    private final StaffDAO staffDAO = new StaffDAO();
    private final UserDAO userDAO = new UserDAO();

    /**
     * Registers a staff member and optionally creates a linked user login account
     * inside a single JDBC transaction (commits only if both inserts succeed).
     */
    public void registerStaffWithOptionalAccount(Staff staff, String username, String plainPassword, String role) throws SQLException {
        boolean createAccount = username != null && !username.isBlank();
        if (!createAccount) {
            staffDAO.insert(staff);
            return;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            User user = new User();
            user.setUsername(username.trim());
            user.setPasswordHash(PasswordUtil.hashPassword(plainPassword));
            user.setRole(role == null || role.isBlank() ? "STAFF" : role);
            user.setActive(true);

            int generatedUserId = userDAO.insertWithConnection(user, conn);
            staff.setUserId(generatedUserId);

            staffDAO.insertWithConnection(staff, conn);

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}