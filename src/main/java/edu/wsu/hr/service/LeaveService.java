package edu.wsu.hr.service;

import edu.wsu.hr.dao.LeaveRequestDAO;
import edu.wsu.hr.dao.StaffDAO;
import edu.wsu.hr.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class LeaveService {

    private final LeaveRequestDAO leaveDAO = new LeaveRequestDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    /**
     * Approves or rejects a leave request and updates the employee's status to ON_LEAVE
     * when approved, inside a single JDBC transaction.
     */
    public void reviewLeaveRequest(int leaveId, int staffId, String decision, int reviewerUserId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            leaveDAO.updateStatusWithConnection(leaveId, decision, reviewerUserId, conn);

            if ("APPROVED".equalsIgnoreCase(decision)) {
                staffDAO.updateStatusWithConnection(staffId, "ON_LEAVE", conn);
            }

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