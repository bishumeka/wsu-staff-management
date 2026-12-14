package edu.wsu.hr.service;

import edu.wsu.hr.dao.UserDAO;
import edu.wsu.hr.model.User;
import edu.wsu.hr.util.PasswordUtil;
import edu.wsu.hr.util.SessionManager;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public Optional<User> authenticate(String username, String plainPassword) throws SQLException {
        Optional<User> userOpt = userDAO.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        User user = userOpt.get();
        if (!user.isActive()) {
            return Optional.empty();
        }
        if (PasswordUtil.verifyPassword(plainPassword, user.getPasswordHash())) {
            SessionManager.setCurrentUser(user);
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public boolean createUserAccount(String username, String plainPassword, String role, boolean active) throws SQLException {
        User user = new User();
        user.setUsername(username.trim());
        user.setPasswordHash(PasswordUtil.hashPassword(plainPassword));
        user.setRole(role);
        user.setActive(active);
        return userDAO.insert(user);
    }

    public boolean resetPassword(int userId, String newPlainPassword) throws SQLException {
        return userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPlainPassword));
    }
}