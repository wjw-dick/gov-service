package com.gov.service.config;

public final class UserContext {
    private static final ThreadLocal<LoginUser> USER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        USER.set(user);
    }

    public static LoginUser get() {
        return USER.get();
    }

    public static Long getUserId() {
        LoginUser user = USER.get();
        return user == null ? null : user.getUserId();
    }

    public static String getUsername() {
        LoginUser user = USER.get();
        return user == null ? null : user.getUsername();
    }

    public static String getRealName() {
        LoginUser user = USER.get();
        return user == null ? null : user.getRealName();
    }

    public static void clear() {
        USER.remove();
    }
}
