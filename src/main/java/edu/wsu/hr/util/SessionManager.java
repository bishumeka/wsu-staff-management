package edu.wsu.hr.util;

import edu.wsu.hr.model.User;

/**
 * Stores the currently authenticated user for role-based access control and logout.
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public static String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "Guest";
    }

    public static void logout() {
        currentUser = null;
    }
}