package com.sleep.util;

import com.sleep.entity.User;

public class SecurityUtil {
    private static final ThreadLocal<User> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(User user) {
        currentUser.set(user);
    }

    public static User getCurrentUser() {
        return currentUser.get();
    }

    public static Long getCurrentUserId() {
        User user = currentUser.get();
        return user != null ? user.getId() : null;
    }

    public static String getCurrentUsername() {
        User user = currentUser.get();
        return user != null ? user.getUsername() : null;
    }

    public static boolean isAdmin() {
        User user = currentUser.get();
        return user != null && user.getRole() == 1;
    }

    public static void clear() {
        currentUser.remove();
    }
}
