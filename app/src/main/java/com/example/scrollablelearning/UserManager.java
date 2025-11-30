package com.example.scrollablelearning;

import android.content.Context;
import android.content.SharedPreferences;

public class UserManager {

    private static final String PREF_NAME = "user_prefs";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    private SharedPreferences prefs;

    public UserManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Save user details (called during sign up)
    public void saveUser(String fullName, String email, String username, String password) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_FULL_NAME, fullName);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_PASSWORD, password);
        editor.apply();
    }

    // Check if any user is registered
    public boolean isUserRegistered() {
        return prefs.contains(KEY_USERNAME) && prefs.contains(KEY_PASSWORD);
    }

    // Validate login credentials
    public boolean validateLogin(String username, String password) {
        String savedUsername = prefs.getString(KEY_USERNAME, null);
        String savedPassword = prefs.getString(KEY_PASSWORD, null);

        if (savedUsername == null || savedPassword == null) {
            return false;
        }

        return savedUsername.equals(username) && savedPassword.equals(password);
    }

    public String getFullName() {
        return prefs.getString(KEY_FULL_NAME, "");
    }

    public String getEmail() {
        return prefs.getString(KEY_EMAIL, "");
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }
}
