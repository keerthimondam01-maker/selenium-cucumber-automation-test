package com.automation.tutorialninja.utils;

public final class TestDataStore {
    private static String email;
    private static String password;
    private TestDataStore() {}
    public static void setCreatedAccount(String e, String p){ email = e; password = p; }
    public static String getEmail(){ return email; }
    public static String getPassword(){ return password; }
}
