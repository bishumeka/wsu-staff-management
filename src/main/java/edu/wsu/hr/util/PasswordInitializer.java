package edu.wsu.hr.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Map;

/**
 * Replaces initial SQL placeholder hashes with real BCrypt hashes on first run.
 */
public final class PasswordInitializer {

    private static final Map<String, String> DEFAULT_PASSWORDS = Map.of(
        "PENDING_BCRYPT_HASH_ADMIN",  "admin123",
        "PENDING_BCRYPT_HASH_STAFF1", "staff123",
        "PENDING_BCRYPT_HASH_STAFF2", "staff123"
    );

    private PasswordInitializer() {
    }

    public static void initializeDefaultPasswords() {
        String sql = "UPDATE users SET password_hash = ? WHERE password_hash = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (Map.Entry<String, String> entry : DEFAULT_PASSWORDS.entrySet()) {
                ps.setString(1, PasswordUtil.hashPassword(entry.getValue()));
                ps.setString(2, entry.getKey());
                int updated = ps.executeUpdate();
                if (updated > 0) {
                    System.out.println("Initialized BCrypt hash for placeholder: " + entry.getKey());
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not initialize default passwords: " + e.getMessage());
        }
    }
}