package com.underworld.services;

public class Session {

    private static String token;
    private static int userId;

    private Session() {}

    public static void setToken(String jwt) {
        token = jwt;
    }

    public static String getToken() {
        return token;
    }

    public static void setUserId(int id) {
        userId = id;
    }

    public static int getUserId() {
        return userId;
    }

    public static void clear() {
        token = null;
        userId = 0;
    }
}
