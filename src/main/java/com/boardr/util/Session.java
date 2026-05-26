package com.boardr.util;

import com.boardr.model.User;

public class Session {
    private static User currentUser = null;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void logout() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isLandlord() {
        return currentUser != null && "Landlord".equals(currentUser.getRole());
    }

    public static boolean isTenant() {
        return currentUser != null && "Tenant".equals(currentUser.getRole());
    }
}
